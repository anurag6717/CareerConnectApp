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
                 subject = "Interview Invitation | Java Developer (Fresher) | Aquity Solutions India Pvt. Ltd.";

                 body = String.format(
                        "<p>Dear %s,</p>" +

                                "<p>Greetings from <b>Aquity Solutions India Private Limited</b>.</p>" +

                                "<p>Thank you for applying for the position of <b>Java Developer – Fresher</b>. " +
                                "After reviewing your profile, we are pleased to invite you for an interview with our technical team.</p>" +

                                "<p><b>Interview Details:</b></p>" +
                                "<p>" +
                                "<b>Position:</b> Java Developer (Fresher)<br>" +
                                "<b>Date:</b> 13 March<br>" +
                                "<b>Location:</b><br>" +
                                "Aquity Solutions India Private Limited<br>" +
                                "1st Floor, Unit No. 103, Reliable Plaza<br>" +
                                "Plot No. K-10, Kalwa Industrial Area<br>" +
                                "Village – Elthen, Airoli<br>" +
                                "Navi Mumbai, Maharashtra" +
                                "</p>" +

                                "<p>Please report <b>15 minutes before</b> the scheduled interview time and carry a copy of your updated resume along with a valid ID proof.</p>" +

                                "<p>If you have any questions or require further information, please feel free to contact us.</p>" +

                                "<p>We look forward to meeting you and discussing your potential contribution to our organization.</p>" +

                                "<p>Be  st Regards,<br>" +
                                "<b>HR Team</b><br>" +
                                "Aquity Solutions India Private Limited</p>",
                        candidate.getFirstName()
                );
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
                .subject("\"Interview Invitation | Java Developer (Fresher) | Aquity Solutions India Pvt. Ltd.\"")
                .body(String.format(
                        "<p>Dear %s,</p>" +

                                "<p>Greetings from <b>Aquity Solutions India Private Limited</b>.</p>" +

                                "<p>Thank you for applying for the position of <b>Java Developer – Fresher</b>. " +
                                "After reviewing your profile, we are pleased to invite you for an interview with our technical team.</p>" +

                                "<p><b>Interview Details:</b></p>" +
                                "<p>" +
                                "<b>Position:</b> Java Developer (Fresher)<br>" +
                                "<b>Date:</b> 13 March<br>" +
                                "<b>Location:</b><br>" +
                                "Aquity Solutions India Private Limited<br>" +
                                "1st Floor, Unit No. 103, Reliable Plaza<br>" +
                                "Plot No. K-10, Kalwa Industrial Area<br>" +
                                "Village – Elthen, Airoli<br>" +
                                "Navi Mumbai, Maharashtra" +
                                "</p>" +

                                "<p>Please report <b>15 minutes before</b> the scheduled interview time and carry a copy of your updated resume along with a valid ID proof.</p>" +

                                "<p>If you have any questions or require further information, please feel free to contact us.</p>" +

                                "<p>We look forward to meeting you and discussing your potential contribution to our organization.</p>" +

                                "<p>Best Regards,<br>" +
                                "<b>HR Team</b><br>" +
                                "Aquity Solutions India Private Limited</p>",
                        candidate.getFirstName()))
                .build();

        sendSimpleMail(recruiterEmail);
    }
}
