# BloodCheck

🔗 **[Live](https://bloodcheck.aesaglik.com)** · 📱 **[Google Play](https://play.google.com/store/apps/details?id=com.ahmeteminsaglik.bloodcheck)** · ▶️ **[Video](https://youtu.be/8S26pvvUJMc)**

A demo medical app for following blood test values in real time. A mock sensor produces random values for each patient. When a value is abnormal, both the patient and the patient's doctor get a push notification.

I built it to work on a full stack project from start to release: backend, mobile app, web panel, notifications and deployment.

![BloodCheck demo](images/Readme/bloodcheck.gif)

## Features

- Three roles: admin, doctor and patient
- Patients see their own results as daily, weekly and monthly charts
- Doctors see the results of the patients assigned to them
- Push notifications for abnormal values (Firebase Cloud Messaging)
- Web panel for the same accounts

**Demo accounts:** `doctor1` to `doctor5` and `patient1` to `patient20`, password `pass`.

## Technologies

- **Backend:** Java 21, Spring Boot 3, Spring Security (JWT), Spring Data JPA, MySQL
- **Mobile:** Flutter, Bloc, fl_chart
- **Web:** React, Vite, Recharts
- **Other:** Firebase Cloud Messaging, Docker

## Run locally

You need JDK 21, Docker (for MySQL), Node.js and Flutter. Commands are for Windows. On macOS and Linux, use `./mvnw` instead of `mvnw.cmd`.

```
git clone https://github.com/AhmetEminSaglik/BloodCheck-Mobil-App.git
cd BloodCheck-Mobil-App
```

**1. Database**

```
cd ws/test
docker compose up -d
```

**2. Backend** (in the `ws` folder). It starts on http://localhost:8081/api/1.0 with the demo accounts.

```
mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=local
```

The mock sensor is off in this profile. To turn it on, set the environment variable `SENSOR_SIMULATOR_ENABLED=true`.

**3. Web panel** (in the `frontend` folder). Create a `.env.local` file with this line, otherwise the page uses the live API:

```
VITE_API_BASE_URL=http://localhost:8081/api/1.0/
```

```
npm install
npm run dev
```

Then open http://localhost:3000.

**4. Mobile app** (in the `flutter-mobil` folder). On the Android emulator, a debug run connects to your local backend.

```
flutter run
```

**Firebase:** the keys are not in this repo. To build the Android app, add your own `google-services.json` to `flutter-mobil/android/app`. To send notifications, add your Firebase admin key as `ws/service-key.json`. The backend also runs without it, but sends no notifications.

## Docker

The images are on Docker Hub: `ahmeteminsaglik/ws-bloodcheck` and `ahmeteminsaglik/react-bloodcheck`. These notes are in Turkish:

- Server setup with Docker Compose: [ws/prod/README.md](ws/prod/README.md)
- Building the images: [backend](ws/docker-push.md), [web panel](frontend/docker-push.md)

## Screenshots

<img src="images/Readme/1.png" alt="BloodCheck screen 1" width="33%"><img src="images/Readme/2.png" alt="BloodCheck screen 2" width="33%"><img src="images/Readme/3.png" alt="BloodCheck screen 3" width="33%">
<img src="images/Readme/4.png" alt="BloodCheck screen 4" width="33%"><img src="images/Readme/5.png" alt="BloodCheck screen 5" width="33%"><img src="images/Readme/6.png" alt="BloodCheck screen 6" width="33%">
