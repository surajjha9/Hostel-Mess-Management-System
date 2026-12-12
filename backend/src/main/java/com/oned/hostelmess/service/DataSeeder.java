package com.oned.hostelmess.service;

import com.oned.hostelmess.config.AppProperties;
import com.oned.hostelmess.model.*;
import com.oned.hostelmess.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Fills an empty database on first start.
 * Demo mode creates users, two weeks of menus, past orders and ratings so every screen has data.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);
    private static final String DEMO_PASSWORD = "1234";

    // One menu per weekday (index 0 = Monday)
    private static final String[] BREAKFAST = {
            "Poha, Jalebi, Tea", "Aloo Paratha, Curd, Tea", "Idli, Sambar, Coconut Chutney, Coffee",
            "Upma, Banana, Tea", "Bread Butter, Paneer Bhurji, Milk", "Chole Bhature, Tea",
            "Sabudana Khichdi, Banana, Tea"};
    private static final String[] LUNCH = {
            "Dal Tadka, Jeera Rice, Roti, Aloo Gobhi, Salad", "Rajma, Rice, Roti, Bhindi Fry, Raita",
            "Kadhi Pakoda, Rice, Roti, Mix Veg", "Chole, Rice, Roti, Lauki Sabzi, Salad",
            "Dal Makhani, Rice, Roti, Aloo Matar, Papad", "Veg Pulao, Raita, Roti, Dal Fry",
            "Sambar, Rice, Roti, Cabbage Sabzi, Pickle"};
    private static final String[] DINNER = {
            "Paneer Butter Masala, Roti, Rice, Kheer", "Mix Dal, Roti, Rice, Baingan Bharta",
            "Veg Biryani, Raita, Salad, Gulab Jamun", "Dal Fry, Roti, Rice, Aloo Shimla Mirch",
            "Matar Paneer, Roti, Rice, Suji Halwa", "Khichdi, Kadhi, Papad, Pickle",
            "Malai Kofta, Roti, Jeera Rice, Ice Cream"};
    private static final String[] COMMENTS = {
            "Very tasty today!", "Roti was a bit hard.", "Loved it", "Need more salt", "Good quantity",
            null, null, "Dal was too watery", "Best meal of the week", null};

    private final AppProperties props;
    private final UserRepository users;
    private final MenuRepository menus;
    private final MealOrderRepository orders;
    private final FeedbackRepository feedback;
    private final NoticeRepository notices;
    private final PasswordEncoder encoder;
    private final MealPolicy policy;

    public DataSeeder(AppProperties props, UserRepository users, MenuRepository menus, MealOrderRepository orders,
                      FeedbackRepository feedback, NoticeRepository notices, PasswordEncoder encoder,
                      MealPolicy policy) {
        this.props = props;
        this.users = users;
        this.menus = menus;
        this.orders = orders;
        this.feedback = feedback;
        this.notices = notices;
        this.encoder = encoder;
        this.policy = policy;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (users.count() > 0) return;

        if (!props.seed().demoData()) {
            users.save(new User("Hostel Admin", props.seed().adminUsername().toLowerCase(),
                    encoder.encode(props.seed().adminPassword()), Role.ADMIN, null));
            log.info("Created admin account '{}'. Change its password after first login.", props.seed().adminUsername());
            return;
        }

        String hash = encoder.encode(DEMO_PASSWORD);
        users.save(new User("Hostel Warden", "admin", hash, Role.ADMIN, null));
        users.save(new User("Mess Kitchen", "kitchen", hash, Role.KITCHEN, null));
        User suraj = users.save(new User("Suraj", "suraj", hash, Role.STUDENT, "204"));
        List<User> students = new ArrayList<>(List.of(suraj));
        String[][] others = {{"Rahul Verma", "rahul", "101"}, {"Priya Patel", "priya", "305"},
                {"Aman Gupta", "aman", "112"}, {"Neha Joshi", "neha", "210"}, {"Karan Singh", "karan", "118"},
                {"Sneha Yadav", "sneha", "302"}, {"Vikas Mehta", "vikas", "207"}};
        for (String[] s : others) students.add(users.save(new User(s[0], s[1], hash, Role.STUDENT, s[2])));

        LocalDate today = policy.today();
        for (LocalDate d = today.minusDays(14); !d.isAfter(today.plusDays(policy.daysAhead())); d = d.plusDays(1)) {
            int w = d.getDayOfWeek().getValue() - 1;
            menus.save(new Menu(d, MealType.BREAKFAST, BREAKFAST[w], "Mess Kitchen"));
            menus.save(new Menu(d, MealType.LUNCH, LUNCH[w], "Mess Kitchen"));
            menus.save(new Menu(d, MealType.DINNER, DINNER[w], "Mess Kitchen"));
        }

        Random rnd = new Random(42);
        for (LocalDate d = today.minusDays(14); d.isBefore(today); d = d.plusDays(1)) {
            for (User s : students) {
                for (MealType m : MealType.values()) {
                    boolean order = rnd.nextDouble() < 0.78;
                    MealOrder o = new MealOrder(s, d, m, order ? ResponseType.ORDER : ResponseType.SKIP);
                    if (order) o.setStatus(OrderStatus.SERVED);
                    orders.save(o);
                    if (order && rnd.nextDouble() < 0.45) {
                        Feedback f = new Feedback(s, d, m);
                        f.setRating(3 + rnd.nextInt(3) - (rnd.nextDouble() < 0.15 ? 1 : 0));
                        f.setComment(COMMENTS[rnd.nextInt(COMMENTS.length)]);
                        feedback.save(f);
                    }
                }
            }
        }
        // Today: other students already responded, Suraj has not (so the demo starts clean).
        for (User s : students.subList(1, students.size())) {
            for (MealType m : MealType.values()) {
                orders.save(new MealOrder(s, today, m, rnd.nextDouble() < 0.8 ? ResponseType.ORDER : ResponseType.SKIP));
            }
        }

        notices.save(new Notice("Welcome to Hostel-Mess",
                "Please mark Order or Skip for every meal. Skipping meals you won't eat helps us reduce food waste.",
                false, "Hostel Warden"));
        notices.save(new Notice("Sunday Special",
                "Malai Kofta, Jeera Rice and Ice Cream for dinner this Sunday!", true, "Mess Kitchen"));

        log.info("Demo data created. Logins (password {}): suraj (student), kitchen, admin", DEMO_PASSWORD);
    }
}
