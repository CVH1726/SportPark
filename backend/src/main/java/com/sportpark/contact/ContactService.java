package com.sportpark.contact;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ContactService {

    private final ContactMessageRepository repository;
    private final ContactRateLimiter rateLimiter;

    public ContactService(ContactMessageRepository repository, ContactRateLimiter rateLimiter) {
        this.repository = repository;
        this.rateLimiter = rateLimiter;
    }

    @Transactional
    public ContactReceipt submit(ContactRequest request, String ip) {
        rateLimiter.acquire(ip);

        ContactMessage entity = new ContactMessage();
        entity.setFullName(request.fullName().trim());
        entity.setEmail(request.email().trim());
        String subject = request.subject() == null ? "" : request.subject().trim();
        entity.setSubject(subject.isEmpty() ? null : subject);
        entity.setMessage(request.message().trim());
        repository.save(entity);

        return new ContactReceipt("Cảm ơn bạn! Chúng tôi đã nhận được tin nhắn và sẽ phản hồi sớm.");
    }
}
