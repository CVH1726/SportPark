package com.sportpark.contact;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** API công khai (không cần đăng nhập) nhận tin nhắn từ form liên hệ ở trang chủ. */
@RestController
@RequestMapping("/api/contact")
public class ContactController {

    private final ContactService contactService;

    public ContactController(ContactService contactService) {
        this.contactService = contactService;
    }

    /** POST /api/contact  { fullName, email, subject?, message } -> 201; lỗi nhập liệu 400; gửi quá nhiều 429. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ContactReceipt submit(@Valid @RequestBody ContactRequest request, HttpServletRequest http) {
        return contactService.submit(request, http.getRemoteAddr());
    }
}
