package com.oned.hostelmess.service;

import com.oned.hostelmess.dto.OrderDtos.*;
import com.oned.hostelmess.exception.ApiException;
import com.oned.hostelmess.model.*;
import com.oned.hostelmess.repository.FeedbackRepository;
import com.oned.hostelmess.repository.MealOrderRepository;
import com.oned.hostelmess.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Kitchen side: head counts, order list, preparation status, CSV export. */
@Service
public class KitchenService {

    private final MealOrderRepository orders;
    private final FeedbackRepository feedback;
    private final UserRepository users;
    private final MenuService menus;
    private final ZoneId zone;

    public KitchenService(MealOrderRepository orders, FeedbackRepository feedback, UserRepository users,
                          MenuService menus, com.oned.hostelmess.config.TimeProvider time) {
        this.orders = orders;
        this.feedback = feedback;
        this.users = users;
        this.menus = menus;
        this.zone = time.zone();
    }

    @Transactional(readOnly = true)
    public DaySummary summary(LocalDate date) {
        long students = users.countByRoleAndActiveTrue(Role.STUDENT);
        List<MealOrder> all = orders.findAllForDate(date);
        List<Feedback> ratings = feedback.findAllForDate(date);
        var dayMenu = menus.day(date);

        List<MealSummary> meals = new ArrayList<>();
        for (MealType meal : MealType.values()) {
            List<MealOrder> m = all.stream().filter(o -> o.getMealType() == meal).toList();
            long ordered = m.stream().filter(o -> o.getResponse() == ResponseType.ORDER).count();
            long skipped = m.size() - ordered;
            var r = ratings.stream().filter(f -> f.getMealType() == meal).mapToInt(Feedback::getRating).summaryStatistics();
            meals.add(new MealSummary(meal,
                    dayMenu.meals().get(meal.ordinal()).items(),
                    ordered, skipped, Math.max(0, students - m.size()),
                    count(m, OrderStatus.PENDING), count(m, OrderStatus.COOKING),
                    count(m, OrderStatus.READY), count(m, OrderStatus.SERVED),
                    r.getCount() == 0 ? null : round1(r.getAverage()), r.getCount()));
        }
        return new DaySummary(date, students, meals);
    }

    @Transactional(readOnly = true)
    public List<OrderDto> list(LocalDate date, MealType meal, OrderStatus status) {
        return orders.findAllForDate(date).stream()
                .filter(o -> meal == null || o.getMealType() == meal)
                .filter(o -> status == null || o.getStatus() == status)
                .sorted((a, b) -> a.getMealType() != b.getMealType()
                        ? a.getMealType().compareTo(b.getMealType())
                        : a.getUser().getName().compareToIgnoreCase(b.getUser().getName()))
                .map(OrderDto::from)
                .toList();
    }

    @Transactional
    public OrderDto updateStatus(Long id, OrderStatus status) {
        if (status == OrderStatus.SKIPPED) throw ApiException.badRequest("SKIPPED is set only by students");
        MealOrder order = orders.findById(id).orElseThrow(() -> ApiException.notFound("Order not found"));
        if (order.getResponse() == ResponseType.SKIP) {
            throw ApiException.badRequest("This student skipped the meal, there is nothing to prepare");
        }
        order.setStatus(status);
        return OrderDto.from(orders.saveAndFlush(order));
    }

    @Transactional
    public BulkStatusResult bulkUpdate(BulkStatusRequest req) {
        if (req.status() == OrderStatus.SKIPPED) throw ApiException.badRequest("SKIPPED is set only by students");
        int n = orders.bulkUpdateStatus(req.date(), req.mealType(), ResponseType.ORDER, req.status(), Instant.now());
        return new BulkStatusResult(n);
    }

    @Transactional(readOnly = true)
    public String exportCsv(LocalDate date) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").withZone(zone);
        StringBuilder sb = new StringBuilder("Date,Meal,Student,Username,Room,Response,Status,Last Updated\n");
        for (OrderDto o : list(date, null, null)) {
            sb.append(o.date()).append(',')
                    .append(o.mealType()).append(',')
                    .append(csv(o.studentName())).append(',')
                    .append(csv(o.username())).append(',')
                    .append(csv(o.roomNumber())).append(',')
                    .append(o.response()).append(',')
                    .append(o.status()).append(',')
                    .append(o.updatedAt() == null ? "" : fmt.format(o.updatedAt()))
                    .append('\n');
        }
        return sb.toString();
    }

    private static long count(List<MealOrder> list, OrderStatus s) {
        return list.stream().filter(o -> o.getStatus() == s).count();
    }

    static Double round1(double v) {
        return Math.round(v * 10.0) / 10.0;
    }

    private static String csv(String s) {
        if (s == null) return "";
        String safe = s.replace("\"", "\"\"");
        // Prevent spreadsheet formula injection.
        if (!safe.isEmpty() && "=+-@".indexOf(safe.charAt(0)) >= 0) safe = "'" + safe;
        return "\"" + safe + "\"";
    }
}
