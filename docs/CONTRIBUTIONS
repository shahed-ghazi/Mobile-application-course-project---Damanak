# Individual Contribution Summary — Damanak (Group 4)

Counts come from the commit history of `main` on 11 December 2026. **Commits** are each member's own commits, excluding merge commits; **merged PRs** are pull requests opened from that member's branches. Shared pull requests (for example #43, a joint upload) are listed under the member who opened the branch. Issue numbers are left for each member to fill in from the Project board.

| Member | Role | Commits | Merged PRs | Issues |
| --- | --- | --- | --- | --- |
| Shahed Al-Harbi | Team lead, foundation and data setup | 14 | #8, #11, #24, #42, #47, #50, #51, #61, #63, #69 | [#__] |
| Fatimah Almassari | Authentication and accounts | 7 | #12, #14, #31, #45, #55, #64 | [#__] |
| Shahad Al-Dossary | Home, warranty status and search | 14 | #13, #32, #41, #48, #52, #57, #65 | [#__] |
| Munirah | Add warranty | 7 | #34, #56, #62, #66 | [#__] |
| Rahaf | Warranty details and service history | 7 | #33, #46, #54, #58, #60, #67 | [#__] |
| Sarah Al-Jabran | Profile, notifications and reminders | 18 | #25, #27, #30, #44, #49, #53, #59, #68 | [#__] |

---

## Shahed Al-Harbi — Team lead, foundation and data setup

- Created and managed the repository and Project board; reviewed and merged the team's pull requests
- Project foundation: Material 3 theme, colours, Tajawal type and spacing tokens; `Routes` and `AppNavHost`; shared header, bottom bar and loading state
- Screens: Splash, Onboarding, Care schedule, Ownership transfer
- Data: Room and KSP setup, `SessionManager`, MaintenanceTask and OwnershipTransfer tables (entity, DAO, repository), connecting Care schedule and Ownership transfer to Room
- Documentation: wireframes, Figma link, entities overview, README

## Fatimah Almassari — Authentication and accounts

- Screens: Sign in, Sign up, Password reset, and their navigation in `AppNavHost`
- Data: User table (entity, DAO, repository) and local accounts connected to Room
- Documentation: style guide, navigation map, entities overview (`entities_at_a_glance.md`)

## Shahad Al-Dossary — Home, warranty status and search

- Screens: Home with summary counts, empty state and status labels; Search and filter
- Logic: `WarrantyStatus` (Active, Expiring soon, Expired) and sorting by urgency; `WarrantyMapper`
- Data: Warranty table (entity, DAO, repository); Home and Search connected to Room through `HomeViewModel` and `SearchViewModel`
- Documentation: system architecture section (M2), M3 section 5

## Munirah — Add warranty

- Screens: Add warranty form, connected to navigation
- Data: Store and Receipt tables (entity, DAO, repository); saving warranty, store and reminder data through `AddEditWarrantyViewModel`
- Documentation: M3 section 3

## Rahaf — Warranty details and service history

- Screens: Warranty details, delete confirmation dialog, Maintenance log, and the Details buttons that open log, care and transfer
- Data: ServiceVisit table (entity, DAO, repository); details and maintenance log connected to Room
- Documentation: M3 AI use section, AI Use Log entries

## Sarah Al-Jabran — Profile, notifications and reminders

- Screens: Profile, Edit profile, Notifications (connected to the bottom bar)
- Data: Reminder table and `ReminderType` (entity, DAO, repository); Profile, Edit profile and Notifications connected to Room
- Documentation: database design sections 4 and 6, AI Use Log updates

---

## AI-authored commits

Five commits on `main` are authored by **Claude** (documentation only: ER diagram and DBML source, moving database documents into `docs/database`, tidying the repository structure). They are listed in the [AI Use Log](../AI_USE_LOG.md).
