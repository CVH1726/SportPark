package com.sportpark.contact;

/** Phản hồi khi đã nhận liên hệ. Không trả id để không lộ số thứ tự tin nhắn. */
public record ContactReceipt(String message) {
}
