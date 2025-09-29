package com.careerconnect.service;

import com.careerconnect.dto.MailBody;

public interface EmailService {
    void sendSimpleMail(MailBody mailBody);
}
