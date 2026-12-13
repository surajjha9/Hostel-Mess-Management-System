package com.oned.hostelmess.service;

import com.oned.hostelmess.dto.AdminDtos.*;
import com.oned.hostelmess.dto.UserDto;
import com.oned.hostelmess.exception.ApiException;
import com.oned.hostelmess.model.*;
import com.oned.hostelmess.repository.FeedbackRepository;
import com.oned.hostelmess.repository.MealOrderRepository;
import com.oned.hostelmess.repository.UserRepository;
import com.oned.hostelmess.security.AuthUser;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

@Service
public class AdminService {

    private final UserRepository users;
    private final MealOrderRepository orders;
    private final FeedbackRepository feedback;
    private final PasswordEncoder encoder;
    private final MealPolicy policy;

    public AdminService(UserRepository users, MealOrderRepository orders, FeedbackRepository feedback,
                        PasswordEncoder encoder, MealPolicy policy) {
        this.users = users;
        this.orders = orders;
        this.feedback = feedback;
        this.encoder = encoder;
        this.policy = policy;
    }

    @Transactional(readOnly = true)
    public List<UserDto> listUsers(Role role) {
        List<User> list = role == null ? users.findAllByOrderByRoleAscNameAsc() : users.findByRoleOrderByNameAsc(role);
        return list.stream().map(UserDto::from).toList();
    }

    @Transactional
    public UserDto create(CreateUserRequest req) {
        String username = req.username().trim().toLowerCase();
        if (users.existsByUsernameIgnoreCase(username)) {
            throw ApiException.conflict("Username '" + username + "' is already taken");
        }
        String room = AuthService.blankToNull(req.roomNumber());
        if (req.role() == Role.STUDENT && room == null) {
            throw ApiException.badRequest("Room number is required for students");
        }
        User u = new User(req.name().trim(), username, encoder.encode(req.password()), req.role(), room);
        u.setEmail(AuthService.blankToNull(req.email()));
        return UserDto.from(users.save(u));
    }

    @Transactional
    public UserDto updateUser(Long id, UpdateUserRequest req) {
        User u = users.findById(id).orElseThrow(() -> ApiException.notFound("User not found"));
        String room = AuthService.blankToNull(req.roomNumber());
        if (u.getRole() == Role.STUDENT && room == null) {
            throw ApiException.badRequest("Room number is required for students");
        }
        u.setName(req.name().trim());
        u.setEmail(AuthService.blankToNull(req.email()));
        u.setRoomNumber(room);
        return UserDto.from(u);
    }

    @Transactional
    public UserDto setActive(Long id, boolean active, AuthUser me) {
        if (id.equals(me.id()) && !active) throw ApiException.badRequest("You cannot deactivate your own account");
        User u = users.findById(id).orElseThrow(() -> ApiException.notFound("User not found"));
        u.setActive(active);
        return UserDto.from(u);
    }

    @Transactional
    public void resetPassword(Long id, String newPassword) {
        User u = users.findById(id).orElseThrow(() -> ApiException.notFound("User not found"));
        u.setPasswordHash(encoder.encode(newPassword));
    }

    /** Usage report for the last {@code days} days, including today. */
    @Transactional(readOnly = true)
    public Report report(int days) {
        int span = Math.max(1, Math.min(days, 90));
        LocalDate to = policy.today();
        LocalDate from = to.minusDays(span - 1L);
        List<MealOrder> list = orders.findByOrderDateBetween(from, to);
        List<Feedback> ratings = feedback.findByMealDateBetween(from, to);

        long totalOrders = list.stream().filter(o -> o.getResponse() == ResponseType.ORDER).count();
        long totalSkips = list.size() - totalOrders;

        Map<MealType, Long> byMeal = new EnumMap<>(MealType.class);
        Map<MealType, Double> ratingByMeal = new EnumMap<>(MealType.class);
        for (MealType m : MealType.values()) {
            byMeal.put(m, list.stream().filter(o -> o.getMealType() == m && o.getResponse() == ResponseType.ORDER).count());
            var st = ratings.stream().filter(f -> f.getMealType() == m).mapToInt(Feedback::getRating).summaryStatistics();
            ratingByMeal.put(m, st.getCount() == 0 ? null : KitchenService.round1(st.getAverage()));
        }

        List<DailyStat> daily = new ArrayList<>();
        for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) {
            final LocalDate day = d;
            List<MealOrder> dayOrders = list.stream().filter(o -> o.getOrderDate().equals(day)).toList();
            var st = ratings.stream().filter(f -> f.getMealDate().equals(day)).mapToInt(Feedback::getRating).summaryStatistics();
            daily.add(new DailyStat(day,
                    countOrders(dayOrders, MealType.BREAKFAST),
                    countOrders(dayOrders, MealType.LUNCH),
                    countOrders(dayOrders, MealType.DINNER),
                    dayOrders.stream().filter(o -> o.getResponse() == ResponseType.SKIP).count(),
                    st.getCount() == 0 ? null : KitchenService.round1(st.getAverage())));
        }

        var all = ratings.stream().mapToInt(Feedback::getRating).summaryStatistics();
        double skipRate = list.isEmpty() ? 0 : KitchenService.round1(100.0 * totalSkips / list.size());
        return new Report(span, from, to, users.countByRoleAndActiveTrue(Role.STUDENT), totalOrders, totalSkips,
                skipRate, all.getCount() == 0 ? null : KitchenService.round1(all.getAverage()),
                byMeal, ratingByMeal, daily);
    }

    private static long countOrders(List<MealOrder> list, MealType meal) {
        return list.stream().filter(o -> o.getMealType() == meal && o.getResponse() == ResponseType.ORDER).count();
    }
}
