package com.careerconnect.service.impl;

import com.careerconnect.dto.MailBody;
import com.careerconnect.entities.Job;
import com.careerconnect.entities.User;
import com.careerconnect.exception.EmailSendingException;
import com.careerconnect.service.EmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    @Value("${spring.mail.username}")
    private String from;


    private final JavaMailSender javaMailSender;

    @Override
    @Async
    public void sendSimpleMail(MailBody mailBody) {
        try {
            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setTo(mailBody.getTo());
            helper.setFrom(from);
            helper.setSubject(mailBody.getSubject());
            helper.setText(mailBody.getBody(), true);

            javaMailSender.send(message);
        } catch (MessagingException e) {
            throw new EmailSendingException("Failed to send email", e);
        }
    }

    @Override
    public void sendStatusUpdateEmail(User candidate, Job job, String status) {
        String subject;
        String body;
        switch (status) {
            case "ACCEPTED":
                subject = "🎉 Congratulations! You are Shortlisted";
                body = String.format(
                        "Hi %s,\n\n" +
                                "Great news! Your application for the job '%s' has been SHORTLISTED by the recruiter.\n\n" +
                                "The recruiter will contact you for the next steps soon.\n\n" +
                                "Best wishes,\nThe Job Portal Team",
                        candidate.getFirstName(), job.getTitle());
                break;

            case "REJECTED":
                subject = "Application Update: Job Rejected";
                body = String.format(
                        "Hi %s,\n\n" +
                                "We regret to inform you that your application for the job '%s' has been REJECTED.\n\n" +
                                "Thank you for your interest and we wish you the best for your future applications.\n\n" +
                                "Best regards,\nThe Job Portal Team",
                        candidate.getFirstName(), job.getTitle());
                break;

            case "REVIEWED":
                subject = "Application Status Updated: Reviewed";
                body = String.format(
                        "Hi %s,\n\n" +
                                "Your application for the job '%s' has been REVIEWED by the recruiter.\n\n" +
                                "Stay tuned for further updates!\n\n" +
                                "Best regards,\nThe Job Portal Team",
                        candidate.getFirstName(), job.getTitle());
                break;

            default:
                subject = "Application Status Updated";
                body = String.format(
                        "Hi %s,\n\nYour application status for the job '%s' has been updated.\n\nBest regards,\nThe Job Portal Team",
                        candidate.getFirstName(), job.getTitle());
        }

        MailBody mailBody = MailBody.builder()
                .to(candidate.getEmail())
                .subject(subject)
                .body(body)
                .build();

        sendSimpleMail(mailBody);
    }

    @Override
    public void sendApplicationEmails(User candidate, User recruiter, Job job) {

        MailBody candidateEmail = MailBody.builder()
                .to(candidate.getEmail())
                .subject("🎉 Application Submitted Successfully!")
                .body(String.format(
                        "Hi %s,\n\n" +
                                "Awesome news! Your application for the position '%s' has been successfully submitted.\n\n" +
                                "Our team will review your profile and get back to you soon. " +
                                "Stay tuned for updates!\n\n" +
                                "Best wishes,\nThe Job Portal Team",
                        candidate.getFirstName(), job.getTitle()))
                .build();

        sendSimpleMail(candidateEmail);

        MailBody recruiterEmail = MailBody.builder()
                .to(recruiter.getEmail())
                .subject("📢 New Application Alert!")
                .body(String.format(
                        "Hello %s,\n\n" +
                                "You’ve received a new application for your job posting '%s'.\n" +
                                "Candidate: %s %s\n\n" +
                                "Please review the application at your earliest convenience and take the next steps.\n\n" +
                                "Thanks,\nThe Job Portal Team",
                        recruiter.getFirstName(), job.getTitle(), candidate.getFirstName(), candidate.getLastName()))
                .build();

        sendSimpleMail(recruiterEmail);
    }
}
