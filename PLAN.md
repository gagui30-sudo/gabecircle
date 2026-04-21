/btweCircle — App Plan
App Overview
Circle is a group-based mental health support app that lets trusted groups — friends, families, and support communities — check in on each other emotionally on a regular basis. Each member completes personalized daily or weekly check-ins powered by an AI companion, with full control over what they share with their group. The app notifies members when someone in their Circle may need support, and provides a curated library of mental health resources alongside a private journaling space.

Key Screens / Views
1. Onboarding & Setup

Welcome screen explaining the app's purpose
Account creation (name, email, password)
Goal selection: why are you joining? (support a loved one, stay connected, personal accountability)
Create or join a Circle via invite link or code
Set check-in frequency preference (daily or weekly)
Privacy preference setup (what to share by default)

2. Home / Dashboard

Today's check-in prompt (if due)
Circle activity feed — shows who has checked in recently (names only, no details unless shared)
Quick-glance group emotional temperature (aggregate, anonymous)
Notifications for missed check-ins or members who may need support
Shortcuts to Journal, Resources, and Circle

3. Check-In Screen

AI-generated personalized prompt based on the user's recent history
Mood selector (emoji scale or 1–10)
Short free-text response field
Optional follow-up questions from the AI
Sharing controls: choose what (if anything) to share with the group before submitting

4. Journal

Private, personal journaling space — never shared unless user chooses
AI companion that asks gentle follow-up questions to guide reflection
Past entries searchable and browsable by date or mood tag
Mood trend visualizations over time

5. Circle View

List of all members in the group
Each member shows: last check-in date, shared mood (if they chose to share), and any shared notes
Gentle visual indicator if someone hasn't checked in in a while
Ability to send a private supportive message to a member
Live presence indicator — small green dot next to a member's name when they are currently active in the app (requires Firebase Realtime Database onDisconnect for reliable offline detection)

6. Notifications & Alerts

Reminder notifications for upcoming check-ins
Inactivity alert: notified when a member hasn't checked in beyond a set threshold
Crisis support prompt: if AI detects distress signals, user is privately asked if they want someone in their Circle notified
All notification preferences fully customizable per user

7. Mental Health Resources

Curated library of articles, guides, and tools organized by topic (anxiety, depression, grief, stress, relationships, etc.)
Crisis hotlines and emergency contacts prominently accessible at all times
"Find a Therapist" directory links
Searchable and filterable by topic, format (article, video, hotline), and language

8. Settings & Privacy

Manage Circle membership (invite, remove, leave)
Notification preferences
Default sharing settings
Account management
Data export and deletion options


Core Features
Group Check-Ins
Members complete a mood-based check-in on a daily or weekly schedule. The AI personalizes each prompt based on prior responses. Users fully control what, if anything, is shared with the group.
AI Companion
A conversational AI guides check-ins and journaling sessions. It remembers context across sessions, identifies emotional patterns, asks thoughtful follow-up questions, and always refers users to professional help when appropriate. It does not act as a therapist.
Inactivity Notifications
If a member has not completed a check-in within a configurable window, the app sends them a gentle nudge. If they continue to be absent, their Circle receives a soft, non-alarming alert encouraging someone to reach out directly.
Crisis Detection & Alerts
If a check-in response suggests significant distress, the AI privately asks the user if they would like someone in their Circle notified. The user retains full control — if they decline, they are offered crisis resources instead. No one is ever alerted without explicit user consent.
Private Journaling
A fully private journaling space with AI-guided prompts. Entries are stored securely and never shared with the group. Users can browse entries, track mood trends, and reflect on progress over time.
Mental Health Resource Library
A curated, searchable library of mental health content including articles, videos, self-help tools, crisis hotlines, and therapist directories. Accessible from anywhere in the app at any time.

Data
User Data

Name, email, hashed password
Profile preferences and notification settings
Check-in frequency and default sharing preferences
Crisis alert consent settings

Check-In Data

Mood score and free-text response per check-in
AI follow-up Q&A per session
What the user chose to share vs. keep private
Timestamp and check-in streak

Journal Data

All journal entries (text)
AI conversation history per journal session
Mood tags and timestamps
Stored fully privately, never accessible to group members

Circle / Group Data

Circle name, invite code, member list
Per-member: last check-in date, shared mood data (only what was explicitly shared)
Group-level aggregate mood trends (anonymized)

Resource Library Data

Curated content metadata (title, description, category, format, link)
Crisis contact information by region
User bookmarks and saved resources

Storage

User and group data: Relational database (e.g., PostgreSQL)
Journal entries and check-in text: Encrypted at rest, stored in a secure database
AI conversation context: Stored per-user session, used to personalize prompts
Resource library: CMS-managed content store (e.g., Sanity or Contentful)
Media / static content: CDN (e.g., Cloudflare)


External Dependencies
AI & Language

Anthropic Claude API or OpenAI GPT API — powers the AI companion, check-in personalization, journaling guidance, and distress detection

Authentication

Auth0 or Supabase Auth — user sign-up, login, and session management

Push Notifications

Firebase Cloud Messaging (FCM) — sends check-in reminders and inactivity alerts to iOS and Android

Payments & Subscriptions

Stripe — handles premium subscription billing if a freemium model is used

Backend Hosting

AWS, Google Cloud, or Render — hosts the API server and database

Database

PostgreSQL (via Supabase or AWS RDS) — structured user, group, and check-in data

Content Management

Sanity or Contentful — manages the mental health resource library, editable without code deployments

CDN

Cloudflare — serves static assets and resource content globally with low latency

Monitoring

Sentry — error tracking and crash reporting
Datadog or AWS CloudWatch — server health and uptime monitoring

Legal & Compliance

HIPAA consideration: Because this app handles sensitive mental health data, legal counsel should review compliance requirements before launch. At minimum, data should be encrypted in transit (TLS) and at rest, with clear privacy policies and data retention controls.