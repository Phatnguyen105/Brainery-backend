# Brainery API Documentation

Base response:

```json
{
  "code": "SUCCESS",
  "message": "Success",
  "data": {}
}
```

## Public

| Method | Endpoint | Role | Request |
|---|---|---|---|
| GET | `/api/courses` | Public | Query: `keyword, categoryId, tagId, level, minPrice, maxPrice, sort, page, size` |
| GET | `/api/courses/{courseId}` | Public | - |
| GET | `/api/courses/featured` | Public | - |
| GET | `/api/courses/{courseId}/sections` | Public | - |
| GET | `/api/categories` | Public | - |
| GET | `/api/tags` | Public | - |
| GET | `/api/certificates/verify/{verificationCode}` | Public | - |
| POST | `/api/payments/webhook/{provider}` | Public/Webhook | Raw provider payload |

## Authenticated User

| Method | Endpoint | Role | Request sample |
|---|---|---|---|
| GET | `/api/me` | Authenticated | - |
| GET | `/api/me/notifications` | Authenticated | Query: `page, size` |
| PATCH | `/api/me/notifications/{notificationId}/read` | Authenticated | - |
| PATCH | `/api/me/notifications/read-all` | Authenticated | - |
| DELETE | `/api/me/notifications/{notificationId}` | Authenticated | - |
| GET | `/api/me/devices` | Authenticated | - |
| POST | `/api/me/devices` | Authenticated | `{ "deviceId": "phone-1", "deviceToken": "token", "platform": "ANDROID", "deviceName": "Pixel", "appVersion": "1.0.0" }` |
| DELETE | `/api/me/devices/{deviceId}` | Authenticated | - |

## Student

| Method | Endpoint | Request sample |
|---|---|---|
| POST | `/api/enrollments` | `{ "courseId": "00000000-0000-0000-0000-000000000000" }` |
| GET | `/api/me/enrollments` | Query: `page, size` |
| GET | `/api/me/enrollments/{courseId}` | - |
| POST | `/api/me/lessons/{lessonId}/progress` | `{ "watchedSeconds": 120, "lastPositionSeconds": 120, "completedPercent": 60, "isCompleted": false }` |
| GET | `/api/me/courses/{courseId}/progress` | - |
| POST | `/api/me/lessons/{lessonId}/complete` | - |
| GET | `/api/me/wishlist` | - |
| POST | `/api/me/wishlist/{courseId}` | - |
| DELETE | `/api/me/wishlist/{courseId}` | - |
| GET | `/api/me/cart` | - |
| POST | `/api/me/cart/items/{courseId}` | - |
| DELETE | `/api/me/cart/items/{courseId}` | - |
| DELETE | `/api/me/cart` | - |
| POST | `/api/me/orders/checkout` | `{ "couponCode": "WELCOME", "paymentMethod": "CARD", "orderSource": "WEB" }` |
| GET | `/api/me/orders` | Query: `page, size` |
| GET | `/api/me/orders/{orderId}` | - |
| POST | `/api/me/payments/{orderId}/transactions` | `{ "provider": "VNPAY", "amount": 100000, "paymentProviderId": "ref", "storePlatform": "WEB" }` |
| GET | `/api/me/transactions` | Query: `page, size` |
| POST | `/api/courses/{courseId}/reviews` | `{ "rating": 5, "content": "Great course" }` |
| PUT | `/api/reviews/{reviewId}` | `{ "rating": 4, "content": "Updated" }` |
| DELETE | `/api/reviews/{reviewId}` | - |
| POST | `/api/lessons/{lessonId}/comments` | `{ "content": "Question", "parentCommentId": null }` |
| PUT | `/api/comments/{commentId}` | `{ "content": "Updated", "parentCommentId": null }` |
| DELETE | `/api/comments/{commentId}` | - |
| GET | `/api/lessons/{lessonId}/quizzes` | - |
| POST | `/api/me/quizzes/{quizId}/submit` | `{ "answers": [{ "questionId": "00000000-0000-0000-0000-000000000000", "answerId": "00000000-0000-0000-0000-000000000000" }] }` |
| GET | `/api/me/quizzes/{quizId}/result` | - |
| GET | `/api/lessons/{lessonId}/assignments` | - |
| POST | `/api/me/assignments/{assignmentId}/submissions` | `{ "fileUrl": "https://example.com/file.pdf" }` |
| GET | `/api/me/certificates` | - |
| GET | `/api/me/downloaded-lessons` | Query: `deviceId` |
| POST | `/api/me/downloaded-lessons` | `{ "deviceId": "phone-1", "lessonId": "00000000-0000-0000-0000-000000000000", "expireAt": "2026-07-01T00:00:00", "fileSize": 1024 }` |
| PATCH | `/api/me/downloaded-lessons/{downloadId}/remove` | - |

## Instructor

| Method | Endpoint | Request sample |
|---|---|---|
| GET | `/api/instructor/courses` | Query: `page, size` |
| POST | `/api/instructor/courses` | `{ "categoryId": "00000000-0000-0000-0000-000000000000", "title": "Java", "slug": "java", "price": 0 }` |
| PUT | `/api/instructor/courses/{courseId}` | `{ "title": "Java Updated", "price": 10 }` |
| DELETE | `/api/instructor/courses/{courseId}` | - |
| POST | `/api/instructor/courses/{courseId}/sections` | `{ "title": "Intro", "sortOrder": 1 }` |
| PUT | `/api/instructor/sections/{sectionId}` | `{ "title": "Intro", "sortOrder": 1 }` |
| DELETE | `/api/instructor/sections/{sectionId}` | - |
| PATCH | `/api/instructor/courses/{courseId}/sections/reorder` | `{ "items": [{ "id": "00000000-0000-0000-0000-000000000000", "sortOrder": 1 }] }` |
| POST | `/api/instructor/sections/{sectionId}/lessons` | `{ "title": "Lesson 1", "lessonType": "VIDEO", "sortOrder": 1, "isPreview": true }` |
| PUT | `/api/instructor/lessons/{lessonId}` | `{ "title": "Lesson Updated" }` |
| DELETE | `/api/instructor/lessons/{lessonId}` | - |
| PATCH | `/api/instructor/sections/{sectionId}/lessons/reorder` | `{ "items": [{ "id": "00000000-0000-0000-0000-000000000000", "sortOrder": 1 }] }` |
| POST | `/api/instructor/courses/{courseId}/resources` | `{ "title": "Slides", "resourceType": "SLIDE", "resourceUrl": "https://example.com/slides.pdf" }` |
| POST | `/api/instructor/lessons/{lessonId}/resources` | `{ "title": "Code", "resourceType": "SOURCE_CODE", "resourceUrl": "https://example.com/code.zip" }` |
| PUT | `/api/instructor/resources/{resourceId}` | `{ "title": "Updated", "resourceType": "LINK", "resourceUrl": "https://example.com" }` |
| DELETE | `/api/instructor/resources/{resourceId}` | - |
| POST | `/api/instructor/lessons/{lessonId}/quizzes` | `{ "title": "Quiz 1", "passingScore": 70, "questions": [] }` |
| PUT | `/api/instructor/quizzes/{quizId}` | `{ "title": "Quiz Updated" }` |
| DELETE | `/api/instructor/quizzes/{quizId}` | - |
| POST | `/api/instructor/lessons/{lessonId}/assignments` | `{ "title": "Homework", "maxScore": 100 }` |
| PUT | `/api/instructor/assignments/{assignmentId}` | `{ "title": "Homework Updated" }` |
| DELETE | `/api/instructor/assignments/{assignmentId}` | - |
| GET | `/api/instructor/assignments/{assignmentId}/submissions` | Query: `page, size` |
| PATCH | `/api/instructor/submissions/{submissionId}/grade` | `{ "score": 90, "feedback": "Good" }` |
| PATCH | `/api/instructor/comments/{commentId}/pin` | - |

## Admin

| Method | Endpoint | Request sample |
|---|---|---|
| GET | `/api/admin/courses` | Query: `status, categoryId, instructorId, keyword, page, size` |
| POST | `/api/admin/courses` | `{ "categoryId": "00000000-0000-0000-0000-000000000000", "instructorId": "00000000-0000-0000-0000-000000000000", "title": "Java", "slug": "java", "price": 0, "status": "DRAFT" }` |
| PUT | `/api/admin/courses/{courseId}` | `{ "title": "Updated", "price": 99 }` |
| DELETE | `/api/admin/courses/{courseId}` | - |
| PATCH | `/api/admin/courses/{courseId}/publish` | - |
| PATCH | `/api/admin/courses/{courseId}/archive` | - |
| PATCH | `/api/admin/orders/{orderId}/mark-paid` | - |
| GET | `/api/admin/transactions` | Query: `page, size` |
| GET | `/api/admin/coupons` | Query: `page, size` |
| POST | `/api/admin/coupons` | `{ "code": "WELCOME", "discountType": "PERCENT", "discountValue": 10 }` |
| PUT | `/api/admin/coupons/{couponId}` | `{ "code": "WELCOME", "discountType": "PERCENT", "discountValue": 15 }` |
| DELETE | `/api/admin/coupons/{couponId}` | - |
| PATCH | `/api/admin/coupons/{couponId}/activate` | - |
| PATCH | `/api/admin/coupons/{couponId}/deactivate` | - |
| POST | `/api/admin/enrollments/{enrollmentId}/certificates` | - |
| POST | `/api/admin/notifications` | `{ "userId": null, "userIds": [], "title": "Notice", "content": "Hello", "notificationType": "SYSTEM" }` |
| GET | `/api/admin/users` | Query: `page, size` |
| GET | `/api/admin/users/{userId}` | - |
| PATCH | `/api/admin/users/{userId}/status` | `{ "status": "ACTIVE" }` |
| PATCH | `/api/admin/users/{userId}/roles` | `{ "roles": ["STUDENT", "INSTRUCTOR"] }` |
| DELETE | `/api/admin/users/{userId}` | - |
| GET | `/api/admin/audit-logs` | Query: `action, entityName, userId, createdFrom, createdTo, page, size` |

## Audit Log Response Example

```json
{
  "code": "SUCCESS",
  "message": "Success",
  "data": {
    "content": [
      {
        "id": "11111111-1111-1111-1111-111111111111",
        "userId": null,
        "actorEmail": "SYSTEM",
        "action": "SEED_DATA",
        "entityName": "AuditLog",
        "entityId": "V9",
        "description": "Seed audit log for API testing",
        "ipAddress": null,
        "userAgent": null,
        "createdAt": "2026-06-03T00:00:00"
      }
    ],
    "page": 0,
    "size": 20,
    "totalElements": 1,
    "totalPages": 1,
    "first": true,
    "last": true
  }
}
```