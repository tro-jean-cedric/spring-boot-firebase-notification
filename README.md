# Spring Boot Firebase Notification Service

A Spring Boot application that provides Firebase Cloud Messaging (FCM) integration for sending push notifications to mobile devices.

## Features

- Register and manage FCM tokens for devices
- Send push notifications to specific devices
- Support for custom notification data and actions
- Cross-platform support (Android/iOS)

## Prerequisites

- Java 11 or higher
- Maven 3.6+
- Firebase project with FCM enabled
- Firebase service account credentials

## Firebase Setup

### 1. Create Firebase Project

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Click "Add project" or select an existing project
3. Enable Firebase Cloud Messaging (FCM)

### 2. Generate Service Account Key

1. In Firebase Console, go to **Project Settings** (gear icon)
2. Navigate to the **Service Accounts** tab
3. Click **"Generate new private key"**
4. Click **"Generate key"** to download the JSON file
5. Save the file as `firebase-service-account.json`

### 3. Add Service Account to Project

1. Copy the downloaded `firebase-service-account.json` file
2. Place it in your Spring Boot project at:
   ```
   src/main/resources/firebase-service-account.json
   ```

**Important:** Add this file to your `.gitignore` to keep credentials secure:
```gitignore
# Firebase credentials
src/main/resources/firebase-service-account.json
```

## Project Structure

```
src/
├── main/
│   ├── java/
│   │   └── com/yourpackage/
│   │       ├── controller/
│   │       ├── service/
│   │       ├── model/
│   │       └── Application.java
│   └── resources/
│       ├── firebase-service-account.json
│       └── application.properties
```

## Installation

1. Clone the repository:
   ```bash
   git clone <repository-url>
   cd spring-boot-firebase-notification
   ```

2. Add Firebase service account file:
   ```bash
   # Place your firebase-service-account.json in src/main/resources/
   ```

3. Build the project:
   ```bash
   mvn clean install
   ```

4. Run the application:
   ```bash
   mvn spring-boot:run
   ```

The application will start on `http://localhost:8088`

## API Endpoints

### 1. Register FCM Token

**Endpoint:** `POST /api/fcm-token`

**Description:** Register or update a device's FCM token for receiving notifications.

**Request Body:**
```json
{
  "fcmToken": "xxx-xxx--xxxxx-xxxx",
  "deviceName": "Infinix NOTE 30 Pro-X678B-H894OPQ-U-OP-250217V838",
  "deviceType": "android"
}
```

**Response:**
```json
{
  "message": "FCM token registered successfully",
  "status": "success"
}
```

**Example using cURL:**
```bash
curl -X POST http://localhost:8088/api/fcm-token \
  -H "Content-Type: application/json" \
  -d '{
    "fcmToken": "your-actual-fcm-token",
    "deviceName": "Infinix NOTE 30 Pro-X678B-H894OPQ-U-OP-250217V838",
    "deviceType": "android"
  }'
```

### 2. Send Notification

**Endpoint:** `POST /api/send-notification`

**Description:** Send a push notification to a specific device.

**Request Body:**
```json
{
    "fcmToken": "xxx-xxx-xxxx-xxx",
    "topic": "alert-info",
    "title": "JAVA Notification",
    "body": "this is a notification from spring boot",
    "action": "do something",
    "data": {
        "name": "Douglace"
    }
}
```

**Response:**
```json
{
  "message": "Notification sent successfully",
  "messageId": "projects/your-project/messages/0:1234567890",
  "status": "success"
}
```

**Example using cURL:**
```bash
curl -X POST http://localhost:8088/api/send-notification \
  -H "Content-Type: application/json" \
  -d '{
    "fcmToken": "your-actual-fcm-token",
    "topic": "alert-info",
    "title": "JAVA Notification",
    "body": "this is a notification from spring boot",
    "action": "do something",
    "data": {
        "name": "Douglace"
    }
  }'
```

## Request Parameters

### FCM Token Registration
- `fcmToken` (string, required): The Firebase Cloud Messaging token
- `deviceName` (string, required): Human-readable device identifier
- `deviceType` (string, required): Device platform (android/ios)

### Send Notification
- `fcmToken` (string, required): Target device FCM token
- `topic` (string, optional): Notification category/topic
- `title` (string, required): Notification title
- `body` (string, required): Notification message body
- `action` (string, optional): Action to trigger when notification is tapped
- `data` (object, optional): Custom data payload

## Dependencies

Add these dependencies to your `pom.xml`:

```xml
<dependency>
    <groupId>com.google.firebase</groupId>
    <artifactId>firebase-admin</artifactId>
    <version>9.2.0</version>
</dependency>

<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>
```

## Configuration

Add to `application.properties`:

```properties
server.port=8088
firebase.service-account-file=firebase-service-account.json
```

## Security Notes

1. **Never commit** your `firebase-service-account.json` file to version control
2. Use environment variables for production deployments
3. Implement proper authentication for your API endpoints
4. Validate and sanitize all input data
5. Consider rate limiting for notification endpoints

## Testing

You can test the endpoints using:

- **Postman**: Import the provided cURL commands
- **HTTPie**: 
  ```bash
  http POST localhost:8088/api/fcm-token fcmToken=your-token deviceName="Test Device" deviceType=android
  ```
- **Frontend Integration**: Use the provided request formats in your mobile app

## Troubleshooting

### Common Issues

1. **"Service account file not found"**
   - Ensure `firebase-service-account.json` is in `src/main/resources/`
   - Check file permissions and name spelling

2. **"Invalid FCM token"**
   - Verify the FCM token is current and valid
   - Tokens expire and need to be refreshed

3. **"Authentication error"**
   - Verify your Firebase service account has FCM permissions
   - Check if the service account key is properly formatted

4. **"App not receiving notifications"**
   - Ensure the mobile app has notification permissions
   - Check if FCM is properly configured in the mobile app

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests if applicable
5. Submit a pull request

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Support

For issues and questions:
- Check the [Firebase Documentation](https://firebase.google.com/docs/cloud-messaging)
- Review the troubleshooting section above
- Open an issue in this repository
