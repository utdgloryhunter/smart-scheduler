package com.splitsmart.api.config;

import com.splitsmart.api.entity.ActivityEvent;
import com.splitsmart.api.entity.AppUser;
import com.splitsmart.api.entity.Expense;
import com.splitsmart.api.entity.ExpenseGroup;
import com.splitsmart.api.entity.ExpenseSplit;
import com.splitsmart.api.entity.GroupMember;
import com.splitsmart.api.entity.Notification;
import com.splitsmart.api.entity.Settlement;
import com.splitsmart.api.entity.enums.ActivityEventType;
import com.splitsmart.api.entity.enums.ExpenseCategory;
import com.splitsmart.api.entity.enums.GroupRole;
import com.splitsmart.api.entity.enums.NotificationType;
import com.splitsmart.api.entity.enums.RecurringFrequency;
import com.splitsmart.api.entity.enums.SplitType;
import com.splitsmart.api.repository.ActivityEventRepository;
import com.splitsmart.api.repository.AppUserRepository;
import com.splitsmart.api.repository.ExpenseGroupRepository;
import com.splitsmart.api.repository.ExpenseRepository;
import com.splitsmart.api.repository.ExpenseSplitRepository;
import com.splitsmart.api.repository.GroupMemberRepository;
import com.splitsmart.api.repository.NotificationRepository;
import com.splitsmart.api.repository.SettlementRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Locale;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedDemoData(AppUserRepository appUserRepository,
                                   ExpenseGroupRepository expenseGroupRepository,
                                   GroupMemberRepository groupMemberRepository,
                                   ExpenseRepository expenseRepository,
                                   ExpenseSplitRepository expenseSplitRepository,
                                   SettlementRepository settlementRepository,
                                   NotificationRepository notificationRepository,
                                   ActivityEventRepository activityEventRepository,
                                   PasswordEncoder passwordEncoder) {
        return args -> {
            if (appUserRepository.count() > 0) {
                return;
            }

            AppUser alex = createUser(appUserRepository, passwordEncoder, "Alex Carter", "alex@splitsmart.dev", "#1F8A70", "USD", "America/New_York");
            AppUser maya = createUser(appUserRepository, passwordEncoder, "Maya Lin", "maya@splitsmart.dev", "#EE6C4D", "USD", "America/Los_Angeles");
            AppUser jordan = createUser(appUserRepository, passwordEncoder, "Jordan Patel", "jordan@splitsmart.dev", "#4F46E5", "USD", "Asia/Kolkata");

            ExpenseGroup baliTrip = createGroup(expenseGroupRepository, "Bali Product Offsite", "Flights, villas, and surf lessons for the team getaway.", "USD", "BALITRIP1", alex);
            ExpenseGroup apartment = createGroup(expenseGroupRepository, "Mission District Apartment", "Shared utilities, groceries, and weekly household spend.", "USD", "MISSION01", maya);

            addMember(groupMemberRepository, baliTrip, alex, GroupRole.OWNER);
            addMember(groupMemberRepository, baliTrip, maya, GroupRole.MEMBER);
            addMember(groupMemberRepository, baliTrip, jordan, GroupRole.MEMBER);
            addMember(groupMemberRepository, apartment, maya, GroupRole.OWNER);
            addMember(groupMemberRepository, apartment, alex, GroupRole.MEMBER);

            Expense villa = createExpense(expenseRepository, baliTrip, alex, alex, "Villa booking", "Booked the five-night villa near Canggu.", ExpenseCategory.TRAVEL, SplitType.EQUAL, new BigDecimal("720.00"), LocalDate.now().minusDays(12), false, RecurringFrequency.NONE);
            addSplit(expenseSplitRepository, villa, alex, new BigDecimal("240.00"), new BigDecimal("33.33"));
            addSplit(expenseSplitRepository, villa, maya, new BigDecimal("240.00"), new BigDecimal("33.33"));
            addSplit(expenseSplitRepository, villa, jordan, new BigDecimal("240.00"), new BigDecimal("33.34"));

            Expense dinner = createExpense(expenseRepository, baliTrip, maya, maya, "Seafood dinner", "Shared dinner after the product workshop.", ExpenseCategory.FOOD, SplitType.EXACT, new BigDecimal("132.00"), LocalDate.now().minusDays(9), false, RecurringFrequency.NONE);
            addSplit(expenseSplitRepository, dinner, alex, new BigDecimal("42.00"), new BigDecimal("31.82"));
            addSplit(expenseSplitRepository, dinner, maya, new BigDecimal("48.00"), new BigDecimal("36.36"));
            addSplit(expenseSplitRepository, dinner, jordan, new BigDecimal("42.00"), new BigDecimal("31.82"));

            Expense surf = createExpense(expenseRepository, baliTrip, jordan, alex, "Surf lesson", "Team lesson with board rental included.", ExpenseCategory.ENTERTAINMENT, SplitType.PERCENTAGE, new BigDecimal("180.00"), LocalDate.now().minusDays(7), false, RecurringFrequency.NONE);
            addSplit(expenseSplitRepository, surf, alex, new BigDecimal("90.00"), new BigDecimal("50.00"));
            addSplit(expenseSplitRepository, surf, maya, new BigDecimal("54.00"), new BigDecimal("30.00"));
            addSplit(expenseSplitRepository, surf, jordan, new BigDecimal("36.00"), new BigDecimal("20.00"));

            Expense utilities = createExpense(expenseRepository, apartment, maya, maya, "Utilities", "Electricity and internet for March.", ExpenseCategory.UTILITIES, SplitType.EQUAL, new BigDecimal("148.00"), LocalDate.now().minusDays(5), true, RecurringFrequency.MONTHLY);
            addSplit(expenseSplitRepository, utilities, maya, new BigDecimal("74.00"), new BigDecimal("50.00"));
            addSplit(expenseSplitRepository, utilities, alex, new BigDecimal("74.00"), new BigDecimal("50.00"));

            Expense groceries = createExpense(expenseRepository, apartment, alex, alex, "Weekend groceries", "Trader Joe's haul for the house.", ExpenseCategory.GROCERIES, SplitType.EQUAL, new BigDecimal("96.00"), LocalDate.now().minusDays(2), false, RecurringFrequency.NONE);
            addSplit(expenseSplitRepository, groceries, maya, new BigDecimal("48.00"), new BigDecimal("50.00"));
            addSplit(expenseSplitRepository, groceries, alex, new BigDecimal("48.00"), new BigDecimal("50.00"));

            Settlement settlement = new Settlement();
            settlement.setGroup(baliTrip);
            settlement.setFromUser(jordan);
            settlement.setToUser(alex);
            settlement.setAmount(new BigDecimal("120.00"));
            settlement.setNote("Partial settlement for the villa upfront.");
            settlement.setSettledAt(Instant.now().minusSeconds(172800));
            settlementRepository.save(settlement);

            saveActivity(activityEventRepository, baliTrip, alex, ActivityEventType.GROUP_CREATED, "Alex Carter created Bali Product Offsite", "Group is ready for expenses and settlements", Instant.now().minusSeconds(1209600));
            saveActivity(activityEventRepository, baliTrip, maya, ActivityEventType.EXPENSE_ADDED, "Maya Lin added Seafood dinner", "Recorded food expense of 132.00 USD", Instant.now().minusSeconds(777600));
            saveActivity(activityEventRepository, apartment, maya, ActivityEventType.EXPENSE_ADDED, "Maya Lin added Utilities", "Recorded utilities expense of 148.00 USD", Instant.now().minusSeconds(345600));
            saveActivity(activityEventRepository, baliTrip, alex, ActivityEventType.SETTLEMENT_RECORDED, "Alex Carter logged a settlement", "Jordan Patel paid Alex Carter 120.00 USD", Instant.now().minusSeconds(172800));

            saveNotification(notificationRepository, maya, NotificationType.GROUP, "Added to Bali Product Offsite", "Alex Carter added you to the new offsite group.", "/groups/" + baliTrip.getId(), Instant.now().minusSeconds(1209600), true);
            saveNotification(notificationRepository, jordan, NotificationType.EXPENSE, "New expense in Bali Product Offsite", "Maya Lin added Seafood dinner.", "/groups/" + baliTrip.getId(), Instant.now().minusSeconds(777600), false);
            saveNotification(notificationRepository, alex, NotificationType.SETTLEMENT, "Settlement received", "Jordan Patel settled part of the villa booking.", "/groups/" + baliTrip.getId(), Instant.now().minusSeconds(172800), false);
            saveNotification(notificationRepository, alex, NotificationType.EXPENSE, "New expense in Mission District Apartment", "Maya Lin added Utilities.", "/groups/" + apartment.getId(), Instant.now().minusSeconds(345600), true);
        };
    }

    private AppUser createUser(AppUserRepository repository, PasswordEncoder passwordEncoder, String fullName, String email, String avatarColor, String currency, String timezone) {
        AppUser user = new AppUser();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode("Password123!"));
        user.setAvatarColor(avatarColor);
        user.setCurrencyPreference(currency);
        user.setTimezone(timezone);
        return repository.save(user);
    }

    private ExpenseGroup createGroup(ExpenseGroupRepository repository, String name, String description, String currency, String inviteCode, AppUser createdBy) {
        ExpenseGroup group = new ExpenseGroup();
        group.setName(name);
        group.setDescription(description);
        group.setDefaultCurrency(currency);
        group.setInviteCode(inviteCode.toUpperCase(Locale.ROOT));
        group.setCreatedBy(createdBy);
        return repository.save(group);
    }

    private void addMember(GroupMemberRepository repository, ExpenseGroup group, AppUser user, GroupRole role) {
        GroupMember member = new GroupMember();
        member.setGroup(group);
        member.setUser(user);
        member.setRole(role);
        member.setJoinedAt(Instant.now().minusSeconds(1296000));
        repository.save(member);
    }

    private Expense createExpense(ExpenseRepository repository,
                                  ExpenseGroup group,
                                  AppUser paidBy,
                                  AppUser createdBy,
                                  String title,
                                  String notes,
                                  ExpenseCategory category,
                                  SplitType splitType,
                                  BigDecimal amount,
                                  LocalDate date,
                                  boolean recurring,
                                  RecurringFrequency recurringFrequency) {
        Expense expense = new Expense();
        expense.setGroup(group);
        expense.setPaidBy(paidBy);
        expense.setCreatedBy(createdBy);
        expense.setTitle(title);
        expense.setNotes(notes);
        expense.setCategory(category);
        expense.setSplitType(splitType);
        expense.setTotalAmount(amount);
        expense.setExpenseDate(date);
        expense.setRecurring(recurring);
        expense.setRecurringFrequency(recurringFrequency);
        return repository.save(expense);
    }

    private void addSplit(ExpenseSplitRepository repository, Expense expense, AppUser user, BigDecimal amount, BigDecimal percentage) {
        ExpenseSplit split = new ExpenseSplit();
        split.setExpense(expense);
        split.setUser(user);
        split.setAmountOwed(amount);
        split.setPercentage(percentage);
        repository.save(split);
    }

    private void saveActivity(ActivityEventRepository repository,
                              ExpenseGroup group,
                              AppUser actor,
                              ActivityEventType eventType,
                              String title,
                              String description,
                              Instant createdAt) {
        ActivityEvent event = new ActivityEvent();
        event.setGroup(group);
        event.setActor(actor);
        event.setEventType(eventType);
        event.setTitle(title);
        event.setDescription(description);
        event.setCreatedAt(createdAt);
        repository.save(event);
    }

    private void saveNotification(NotificationRepository repository,
                                  AppUser user,
                                  NotificationType type,
                                  String title,
                                  String body,
                                  String link,
                                  Instant createdAt,
                                  boolean isRead) {
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setType(type);
        notification.setTitle(title);
        notification.setBody(body);
        notification.setLink(link);
        notification.setCreatedAt(createdAt);
        notification.setRead(isRead);
        repository.save(notification);
    }
}
