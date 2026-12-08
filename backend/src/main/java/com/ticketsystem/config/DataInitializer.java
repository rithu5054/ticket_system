package com.ticketsystem.config;

import com.ticketsystem.entity.*;
import com.ticketsystem.repository.AIAnalysisRepository;
import com.ticketsystem.repository.TicketMessageRepository;
import com.ticketsystem.repository.TicketRepository;
import com.ticketsystem.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Data seeder that populates default demo accounts and sample support tickets
 * on startup if the database is currently empty.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final TicketRepository ticketRepository;
    private final TicketMessageRepository messageRepository;
    private final AIAnalysisRepository aiAnalysisRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           TicketRepository ticketRepository,
                           TicketMessageRepository messageRepository,
                           AIAnalysisRepository aiAnalysisRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.ticketRepository = ticketRepository;
        this.messageRepository = messageRepository;
        this.aiAnalysisRepository = aiAnalysisRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            log.info("Database already contains users. Skipping initial demo seed.");
            return;
        }

        log.info("Seeding initial demo users and sample support tickets...");

        // 1. Create Demo Users with BCrypt encrypted passwords
        User admin = new User("System Administrator", "admin@ticketsystem.com", passwordEncoder.encode("Admin@123"), Role.ROLE_ADMIN);
        User agent = new User("Sarah Jenkins (Agent)", "agent@ticketsystem.com", passwordEncoder.encode("Agent@123"), Role.ROLE_AGENT);
        User customer = new User("Alex Rivera (Customer)", "customer@ticketsystem.com", passwordEncoder.encode("Customer@123"), Role.ROLE_CUSTOMER);

        userRepository.save(admin);
        userRepository.save(agent);
        userRepository.save(customer);

        // 2. Create Sample Tickets
        // Ticket 1: Classic Billing issue for AI intelligence demonstration
        Ticket ticket1 = new Ticket(
                "Charged twice for my monthly subscription",
                "Hi, I noticed on my credit card statement that I was billed twice ($49.99 x 2) for my Pro plan subscription on September 1st. Please reverse the duplicate charge as soon as possible.",
                TicketCategory.BILLING,
                TicketPriority.HIGH,
                customer
        );
        ticketRepository.save(ticket1);

        // Ticket 2: Technical Error with ongoing conversation
        Ticket ticket2 = new Ticket(
                "Cannot access dashboard analytics - HTTP 500 error",
                "Whenever I click on the Analytics tab on the web portal, the page spins for 10 seconds and crashes with a '500 Internal Server Error'. This is blocking my team's weekly reporting.",
                TicketCategory.TECHNICAL,
                TicketPriority.URGENT,
                customer
        );
        ticket2.setStatus(TicketStatus.IN_PROGRESS);
        ticket2.setAssignedAgent(agent);
        ticketRepository.save(ticket2);

        // Add message thread to Ticket 2
        TicketMessage msg1 = new TicketMessage(
                "Could you provide us with your organization ID and the browser version you are experiencing this on?",
                ticket2,
                agent
        );
        messageRepository.save(msg1);

        TicketMessage msg2 = new TicketMessage(
                "Yes, our Org ID is ORG-8821 and I am on Chrome 128 on Windows 11.",
                ticket2,
                customer
        );
        messageRepository.save(msg2);

        // Ticket 3: Feature Request
        Ticket ticket3 = new Ticket(
                "Request: Add dark mode toggle to the web portal",
                "It would be great to have a native dark mode theme available for the customer portal for late-night viewing. Thanks for considering!",
                TicketCategory.FEATURE_REQUEST,
                TicketPriority.LOW,
                customer
        );
        ticket3.setStatus(TicketStatus.RESOLVED);
        ticket3.setAssignedAgent(agent);
        ticketRepository.save(ticket3);

        // Pre-seed AI Analysis for Ticket 1 so agent can immediately view intelligence
        AIAnalysis aiAnalysis1 = new AIAnalysis(
                TicketCategory.BILLING,
                TicketPriority.HIGH,
                Sentiment.NEGATIVE,
                "Customer reports duplicate $49.99 charge on credit card for monthly Pro subscription. High urgency for refund.",
                "Hello Alex,\n\nThank you for bringing this to our attention. We sincerely apologize for the duplicate charge on your credit card for the Pro plan.\n\nOur billing team has verified the duplicate transaction. We have initiated a full refund of $49.99 back to your original payment method. Depending on your bank, this should reflect on your statement within 3 to 5 business days.\n\nPlease let us know if we can assist you with anything else.\n\nBest regards,\nSarah Jenkins - Customer Support Team",
                ticket1
        );
        aiAnalysisRepository.save(aiAnalysis1);

        log.info("Demo data seeding completed successfully.");
        log.info("Demo Logins -> Admin: admin@ticketsystem.com / Admin@123 | Agent: agent@ticketsystem.com / Agent@123 | Customer: customer@ticketsystem.com / Customer@123");
    }
}
