# MyMechanics | Product and architecture decision log
**Revision:** 2026-12-15 · Living design; proposals are not production commitments.

## 1. Product vision and current baseline
Two-sided automotive marketplace: customers book mobile mechanics and, later, workshop appointments; registered approved providers fulfil work. Launch with a small vetted provider network and limited service region before expanding. No claim that demand, pricing or safety has been validated commercially.

| Milestone | Status |
|---|---|
| Keycloak authentication, roles, JWT audience and email verification | Reported working |
| Customer profile, addresses, vehicles, onboarding | Reported tested in Postman |
| Service catalogue (8 categories, 23 services) | Reported tested in Postman |
| Customer booking creation, history, timeline, cancel | Reference module supplied; integration/test pending |
| Provider onboarding, matching, quotes, fulfilment | Planned |
| Identity verification, subscriptions, payments, disputes | Planned |

Stack: Spring Boot 4.2 / Security 7.2, PostgreSQL 17, Keycloak 26, Docker Compose, Postman; planned Angular PWA, separate Angular Keycloakify login theme. Keycloak owns identity, email verification and realm roles; application DB owns business data. Keep the two PostgreSQL volumes separate. Backend enforces permissions, not Angular alone.

## 2. Roles and access
CUSTOMER: own profile, vehicles, addresses, bookings and overview. MECHANIC: provider workflows, approved services, assigned jobs and dashboard. ADMIN: provider review, catalogue maintenance, disputes and platform oversight. Public registration starts with CUSTOMER; never self-assign ADMIN or verified mechanic access. A mechanic may also be a customer. Future workshops use provider memberships and scoped staff permissions, not a shared login. Ownership/assignment checks are additional to roles. JWTs must be intended for the API; avoid embedding mutable subscription or verification state solely in tokens.

## 3. Catalogue and bookings
Catalogue categories/items remain DB-managed. Pricing models INSPECTION_QUOTE and SERVICE_QUOTE; no fixed prices until standardized. Item availability controls ASAP vs SCHEDULED separately from MOBILE vs WORKSHOP. Booking references are immutable, with address, service and basic vehicle snapshots. Only onboarded verified customers may create bookings in the current MVP. No provider matching, charges or guaranteed appointment at creation. Customer may select saved address or temporary service address; a workshop location will be derived from a selected provider in future. An unsafe roadside job should be referred to appropriate emergency/towing assistance rather than promise on-site repair. Exact location is private.

### State machine
Implemented: REQUESTED -> CANCELLED (customer, before assignment). Planned: REQUESTED -> SEARCHING -> QUOTED -> CONFIRMED -> EN_ROUTE -> ARRIVED -> IN_PROGRESS -> COMPLETED; alternatives EXPIRED, NO_MECHANIC_AVAILABLE, CANCELLED, DISPUTED (or a separate dispute state). Define permitted transitions, actor, fees/refunds and audit before implementing each. Workshop flow can skip EN_ROUTE. Quote acceptance must atomically assign one provider and invalidate competing quotes; use DB locks/constraints. Diagnostic work may require a second quote, no unapproved extra charges. A scheduled request is a preferred time, not confirmed availability.

## 4. Provider architecture (planned)
ServiceProvider type INDEPENDENT_MECHANIC or WORKSHOP. Both registered and reviewed; provider_services links to catalogue UUIDs. Provider profiles hold coverage, capability, supported vehicles, availability, qualifications and approval. Workshops can have memberships, roles, employees, locations and capacity; individual job assignment is separate from provider assignment. Add service_provider_id and assigned_mechanic_id only once FK targets and assignment rules exist. Start with mobile, then workshop scheduling. Matching filters active, approved, eligible provider and service capability, delivery mode, availability and distance; then ranks based on transparent rules. No exact customer address, registration plate, contact or ID to unassigned candidates; approximate area and necessary vehicle/service info only. No live location tracking until consent, scope and retention are designed.

## 5. Trust and safety (future release gate; implement alongside subscriptions)
**Decision:** identity verification is a separate safety gate for both parties and not a premium entitlement. Development MVP may omit it; before public marketplace launch evaluate and enable it for booking/accepting jobs. Verification status and account activation independent of onboarding, roles, subscription and provider approval. User may log in, correct profile or request review without being able to transact. Do not suspend access to existing job support/disputes solely because verification expires.

Proposed flow: verified email -> complete profile -> verify mobile -> document authenticity/identity check with a vetted verification vendor -> consented live selfie/liveness and one-to-one face-to-document matching -> review where necessary -> activate if passed. Face presence alone is insufficient. Avoid face search, surveillance, or predicting trustworthiness from appearance. Identity checks do not establish criminal intent or guarantee payment/safety. Workshops also verify business/authorized representative and individual staff dispatched to jobs; review trade qualifications/insurance as appropriate. Offer accessible non-biometric/manual alternative and human review/appeal on false matches or failures. No automatic public sharing of photos, IDs or match scores.

Proposed data model: identity_verifications (subject, provider reference, status NOT_STARTED/PENDING/VERIFIED/REJECTED/EXPIRED/REVIEW_REQUIRED, timestamps, expiry, method, limited reason code); account activation status derived/enforced server-side. Store only minimal result/reference where possible, not raw selfie/ID or biometric templates; vendor-hosted capture, encrypted transport/storage, strict staff access and audit, retention/deletion policy, signed idempotent callbacks, abuse/rate limits. No data in JWT/logs/Postman fixtures. Never use biometric data for unrelated purposes. Before selecting a vendor, complete privacy and security impact assessment, lawful processing basis and required authorizations, notices, retention, cross-border transfer and operator-contract review under South African POPIA. Biometrics are special personal information; see Information Regulator guidance https://inforegulator.org.za/wp-content/uploads/2020/07/Guidance-Note-Processing-Special-PersonalInformation-20210628-004.pdf and Act https://www.gov.za/documents/protection-personal-information-act . Obtain qualified legal/privacy advice before launch.

Operational safeguards: verified provider badge with limited meaning; arrival PIN (short-lived and scoped, never substitutes for checking identity), share trip/job details with trusted contact if opted in, report/block provider or customer, incident escalation, emergency help instructions, staff training, audit trails, masked communication, restrict location to assigned provider for required period, allow cancellation when unsafe. Define reporting/appeal policy and human escalation. No claim of guaranteed safety.

## 6. Commercial model (hypotheses)
Customer free entry to build demand; optional Plus later. Mechanic free/pro/business subscription with reduced commission or additional tools; workshop plan supports staff and business reporting. Earlier illustrative rates R0/15%, R299/8%, R699/3% are not finalized. Potential commission on call-out/labour rather than parts; validate unit economics, taxes, processing fees and provider agreement. Parts can be customer-supplied or provider-sourced on accepted quote, supplier partnerships later. Subscriptions: plans, entitlements, subscriptions and billing status in PostgreSQL. Enforce plan limits on server, never via self-asserted roles. No paid bypass of identity/approval. Verify subscription cancellation, renewal and downgrade rules.

Payments: use a suitable payment provider and supported marketplace settlement; do not hold funds yourself without appropriate legal/payment compliance. Quote totals itemized in ZAR using decimal amounts, explicit approval, customer payment authorization/deposit or collection where supported, verified payment webhooks, reconcile retries, refunds, cancellations, no-shows and chargebacks. Provider payout only per agreed fulfilment/dispute policy. Identity checks do not prevent nonpayment; payment authorization and dispute handling are separate. No payment collection in current booking module.

## 7. Delivery roadmap
1. Confirm booking API, SQL and negative Postman tests; customer-only UI later.
2. Provider onboarding and verification of skills/business; provider catalogue and availability.
3. Matching and quotations; confirm appointments, job progress, audit, cancellation policy.
4. Identity, subscription/entitlements and payment safety design + implementation; production release gate. Pilot with trusted mechanics, human escalation and appropriate consent.
5. Angular PWA customer overview and provider dashboard (can develop in parallel); workshops; vehicle digital service history; parts suppliers and fleet tooling later.

## 8. Open decisions before launch
Service area/coverage, availability promises and hours, emergency/towing partnerships, exact provider vetting, privacy/vendor/legal basis and manual verification alternatives, cancellation/no-show fees, quotes and payment flow, commissions/taxes, insurance/liability, dispute policy, provider data exposure and retention, subscription benefits/limits. No unimplemented feature is marked complete.
