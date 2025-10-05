package com.careerconnect.service;

import com.careerconnect.dto.MailBody;
import com.careerconnect.entities.Job;
import com.careerconnect.entities.User;

public interface EmailService {
    void sendSimpleMail(MailBody mailBody);
    void sendStatusUpdateEmail(User candidate, Job job, String status);
    void sendApplicationEmails(User candidate, User recruiter, Job job);
}
