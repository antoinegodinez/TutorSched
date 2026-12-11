# 📚 TutorSched - Mobile Tutoring Scheduling System

An Android application developed as a final project for Individual Laboratory (INTPROG). TutorSched connects **Learners**, **Tutors**, and **Coordinators** to manage academic tutorial sessions, tutor availability, and booking requests with real-time Cloud Firestore synchronization and conflict prevention.

## 🚀 Key Features & Workflow
* **Role-Based Authentication & Profiles (`LoginActivity`):**
  * Sign in or create an account with role assignment (**Learner**, **Tutor**, or **Coordinator**) backed by Firebase Authentication and Cloud Firestore (`users/{uid}`).
* **Learner Dashboard & Dynamic Tutor Directory (`MainActivity`):**
  * Loads active tutor profiles dynamically from Cloud Firestore (`tutorProfiles`), displaying tutor names, subjects, and available schedules.
* **Session Booking & Scheduling Validation (`BookingActivity`):**
  * Interactive date and start/end time pickers with input validation (blocks empty fields, past dates, past times on the current day, and invalid `endTime <= startTime` ranges).
  * Displays each tutor's listed availability window and checks selected times against that schedule.
  * Prevents double-booking by checking existing `Confirmed` sessions on the selected date for time-interval overlaps (`proposedStart < existingEnd && proposedEnd > existingStart`).
* **Learner Booking Management (`MyBookingsActivity`):**
  * Tracks bookings chronologically (`Pending`, `Confirmed`, `Declined`, `Cancelled`, `Completed`) and allows learners to cancel or delete eligible pending requests (with delete confirmation and automatic hiding of actions once confirmed or completed).
* **Tutor Schedule & Request Management (`TutorScheduleActivity`):**
  * Displays incoming requests sorted chronologically, re-checks confirmed sessions for time-interval conflicts before approving (`Confirmed`), allows declining (`Declined`), and supports marking `Confirmed` sessions as `Completed`.
* **Coordinator Oversight (`CoordinatorDashboardActivity`):**
  * Provides system-wide summary metrics (`Total`, `Pending`, `Confirmed`, `Completed`) and read-only monitoring across all tutor–learner sessions.

## 🗄️ Database Architecture (Cloud Firestore)
* **`users/{userId}`:** `fullName`, `email`, `role`, `createdAt`
* **`tutorProfiles/{tutorId}`:** `tutorId`, `fullName`, `subjects`, `availability`, `isAvailable`
* **`bookings/{bookingId}`:** `learnerId`, `learnerName`, `tutorId`, `tutorName`, `subject`, `sessionDate`, `startTime`, `endTime`, `startMinutes`, `endMinutes`, `timeSlot`, `status`, `createdAt`, `updatedAt`

## 🛠️ Tech Stack
* **Language:** Kotlin
* **UI & Navigation:** Android Views, RecyclerView, Custom Adapters, Explicit Intents, XML Layouts
* **Backend & Database:** Firebase Authentication & Cloud Firestore
* **IDE:** Android Studio

---
*Developed for University of Cebu - Banilad | College of Computer Studies.*
