<p align="center"><img src="../assets/banners/erd.svg" alt="Sơ đồ thực thể - quan hệ (ERD)" width="100%"></p>

[🏠 Mục lục tài liệu](../README.md)

# ERD

Sơ đồ quan hệ sinh từ database sau khi chạy migration. Chi tiết cột: [database-schema.md](database-schema.md).

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ccfbf1","primaryBorderColor":"#0d9488","primaryTextColor":"#0f1923","lineColor":"#f97316","secondaryColor":"#ffedd5","tertiaryColor":"#eff6ff","actorBkg":"#1b2d3d","actorTextColor":"#f1f5f9","actorBorder":"#2dd4bf","noteBkgColor":"#ffedd5","textColor":"#0f1923","actorLineColor":"#94a3b8","signalColor":"#f97316","signalTextColor":"#f97316","labelTextColor":"#0f1923","loopTextColor":"#f97316"}}}%%
erDiagram
    sport_groups |o--o{ activities : "group_id"
    users ||--o{ activities : "organizer_id"
    parks ||--o{ activities : "park_id"
    sports ||--o{ activities : "sport_id"
    activities ||--o{ activity_registrations : "activity_id"
    users ||--o{ activity_registrations : "user_id"
    sport_groups ||--o{ group_announcements : "group_id"
    sport_groups ||--o{ group_highlights : "group_id"
    sport_groups ||--o{ group_members : "group_id"
    users ||--o{ group_members : "user_id"
    sport_groups ||--o{ group_rules : "group_id"
    news ||--o{ news_paragraphs : "news_id"
    users ||--o{ notifications : "user_id"
    parks ||--o{ park_facilities : "park_id"
    parks ||--o{ park_sports : "park_id"
    sports ||--o{ park_sports : "sport_id"
    users ||--o{ refresh_tokens : "user_id"
    users ||--o{ sport_groups : "leader_id"
    parks |o--o{ sport_groups : "park_id"
    sports ||--o{ sport_groups : "sport_id"
    sports |o--o{ users : "favorite_sport_id"
    users {
        bigint id PK
        varchar email
        varchar password_hash
        varchar full_name
        varchar phone
        varchar avatar_url
        varchar skill_level
        varchar role
        varchar status
        timestamptz created_at
        timestamptz updated_at
        date birth_date
        varchar address
        varchar bio
        bigint favorite_sport_id FK
    }
    sports {
        bigint id PK
        varchar code UK
        varchar name
        varchar icon
        varchar color
    }
    parks {
        bigint id PK
        varchar slug UK
        varchar name
        varchar district
        varchar ward
        varchar address
        varchar open_hours
        varchar area_size
        varchar crowd_level
        numeric rating
        text description
        varchar image_url
        double latitude
        double longitude
        varchar status
        timestamptz created_at
        timestamptz updated_at
    }
    park_sports {
        bigint park_id FK, PK
        bigint sport_id FK, PK
    }
    park_facilities {
        bigint park_id FK, PK
        integer sort_order PK
        varchar content
    }
    sport_groups {
        bigint id PK
        varchar name
        bigint sport_id FK
        bigint park_id FK
        bigint leader_id FK
        varchar join_policy
        varchar schedule_text
        text description
        varchar level_text
        varchar fee_text
        varchar meeting_point
        date founded_on
        integer max_members
        boolean recruiting
        varchar image_url
        varchar status
        timestamptz created_at
        timestamptz updated_at
    }
    group_highlights {
        bigint group_id FK, PK
        integer sort_order PK
        varchar content
    }
    group_rules {
        bigint group_id FK, PK
        integer sort_order PK
        varchar content
    }
    group_members {
        bigint id PK
        bigint group_id FK, UK
        bigint user_id FK, UK
        varchar role
        varchar status
        timestamptz created_at
    }
    group_announcements {
        bigint id PK
        bigint group_id FK
        varchar title
        text body
        boolean pinned
        timestamptz created_at
    }
    activities {
        bigint id PK
        varchar title
        bigint sport_id FK
        bigint park_id FK
        bigint organizer_id FK
        varchar organizer_label
        bigint group_id FK
        varchar meeting_point
        timestamptz start_time
        timestamptz end_time
        varchar schedule_text
        integer cost_amount
        varchar level
        integer max_participants
        boolean registration_open
        varchar equipment_note
        text description
        varchar image_url
        varchar status
        timestamptz created_at
        timestamptz updated_at
    }
    activity_registrations {
        bigint id PK
        bigint activity_id FK, UK
        bigint user_id FK, UK
        varchar status
        timestamptz created_at
    }
    notifications {
        bigint id PK
        bigint user_id FK
        varchar title
        text message
        varchar icon
        timestamptz read_at
        timestamptz created_at
        varchar category
    }
    news {
        bigint id PK
        varchar category
        varchar title
        varchar summary
        varchar image_url
        date published_on
        varchar status
        timestamptz created_at
        timestamptz updated_at
    }
    news_paragraphs {
        bigint news_id FK, PK
        integer sort_order PK
        text content
    }
    contact_messages {
        bigint id PK
        varchar full_name
        varchar email
        varchar subject
        text message
        boolean handled
        timestamptz created_at
    }
    refresh_tokens {
        bigint id PK
        bigint user_id FK
        varchar token_hash UK
        timestamptz expires_at
        timestamptz revoked_at
        timestamptz created_at
    }
```

`notifications.category` được thêm ở V3; các cột hồ sơ của `users` và bảng `refresh_tokens` được thêm ở V2.

---

[⬅️ Từ điển dữ liệu](database-schema.md) · [Migration với Flyway ➡️](migration-guide.md)
