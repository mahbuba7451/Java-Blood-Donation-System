# BloodLink — Blood Donation Management System (Java Swing V3)

**Student:** Mahbuba Chowdhury Eity  
**Student ID:** 252-134-003

This is a Java desktop redevelopment of the previous Python/CustomTkinter/SQLite Blood Donation Management System. It uses Java Swing and three object-serialized entity record files instead of a database.

## Version 3 - Burgundy theme and ready-to-use demo data

![Dashboard with fictional sample data](docs/screenshots/dashboard.png)

- A custom deep burgundy, warm white and rose desktop UI with modern sign-in screen, active sidebar, styled record cards and status badges.
- A dashboard with live donor counts, a bar chart, a request-status doughnut chart, recent requests and unmatched-request alerts.
- Search, sortable JTable records, blood-group/status filters and live record counts.
- A matching center that lists open requests in date order and suggests available donors with the same blood group.
- Requested, allocated and outstanding quantities. Additional allocation above requested quantity is blocked; completion requires full allocation for new or updated requests.
- An administrator reports page with blood-group analytics, allocation rate and filtered CSV export of aggregate counts (no contact details).
- First run automatically creates 18 fictional donors, 12 requests and 6 donation links. Existing data is preserved; the manual **Load sample records** action is available only when all three record lists are empty.
- Show/hide password, demo login autofill buttons and role-based screens.

## Requirements and features

- Three related entity classes: `Donor`, `BloodRequest` and `Donation` (the link entity).
- Three record forms: `DonorForm`, `RequestForm` and `DonationForm`.
- `java.util.Date` fields and a custom popup calendar date picker.
- `BloodGroup`, `Availability` and `RequestStatus` enums, with JComboBox and a JRadioButton/ButtonGroup.
- JTable with search filtering, sorting and record selection.
- JMenuBar and navigation buttons for forms.
- Add, view, update and delete for all three entities (administrator).
- Login, user registration, role-based navigation, dashboard and user's own request status.
- Matching requires identical blood groups and an available donor; saves donor/request IDs in a Donation record, changes availability and sets Pending requests to Matched.
- Selection of linked rows lets the administrator update or delete donation records; linked donor/request records cannot be deleted until their donation records are removed.
- All records persist across restarts. The three entity files and their serialized model classes remain unchanged from V1.

This is an **academic desktop demonstration**, not a clinical compatibility, eligibility or blood-bank system. Exact blood-group equality is only a simplified matching rule.

## How to run in VS Code

1. Install JDK 21 (a full Java Development Kit) and Visual Studio Code.
2. Install the **Extension Pack for Java** in VS Code.
3. Extract the project ZIP and open the entire `Java_Blood_Donation_System` folder using File > Open Folder.
4. Open `src/Main.java`. Press **Run** above the main method, or F5.

No Maven, external date picker, SQLite, or additional JARs are required.

### Terminal alternative

From the project directory:

```sh
javac -d out src/*.java
java -cp out Main
```

## Demo login

- Admin email: `admin@blooddonation.com`
- Admin password: `Admin@123`

- Demo normal user email: `demo@example.test`
- Demo normal user password: `Demo@123`

These are public sample credentials for academic demonstrations, not for real-world use. Use **Demo admin** or **Demo user** to fill the corresponding login fields, then click **Sign in**. The demo user is created only on a brand-new installation and owns the 12 fictional requests; a regular registered user can also submit their own requests. The first run shows demo data automatically (no manual data entry is needed). Registration cannot grant administrator access.

## Files

```
Java_Blood_Donation_System/
  src/                   All Java source files
  test/ProjectTest.java  Automated self-test
  docs/                  ERD, class diagram, demo guide
  .vscode/               VS Code source and launch settings
  data/                  Created automatically on first run
      donors.dat         Serialized ArrayList<Donor>
      requests.dat       Serialized ArrayList<BloodRequest>
      donations.dat      Serialized ArrayList<Donation>
      accounts.properties   Support file with salted password hashes
  out/                   Build output (not committed)
```

Each main entity is stored in a separate file using ObjectOutputStream and ObjectInputStream in DataStore.java. Account credentials are support information kept separately in a Properties file; they are not a fourth serialized entity list. Keep the three .dat files together. Use only files produced by this application; Java deserialization is not intended for untrusted inputs. This classroom implementation assumes one instance and a writable local directory, and writing multiple files is not a database transaction. Back up the entire data folder before replacing it.

The original Python ZIP contained no existing database file. V3 starts with fictional demo entity records only on a brand-new installation. Authentication uses an email, name and password; separate user profile phone and donor-to-account IDs from the SQL schema are simplified. Requests retain their owner email. The main three entity relationships are preserved.

## Upgrade from an earlier version

Extract the new ZIP into a separate folder and run Main.java. On a new installation, the three data lists contain fictional demo records after the first run. If you want your previous local records, close both apps, back up the entire old data folder and copy it into the new folder before the first run; the serialized model definitions and account format are unchanged. Do not merge individual files. Existing data is never automatically overwritten or augmented, even when all records are empty. To populate a previously empty project with sample data, use the admin-only Load sample records button. Old inconsistent quantities are not silently recalculated; review and correct them using the normal forms.

## Automated test

With a full JDK and a terminal opened at the project directory:

```sh
javac -d out src/*.java test/*.java
java -Djava.awt.headless=true -cp out ProjectTest
```

The included test uses a temporary data directory. It checks persistence, matching, user/admin permissions, linked record protection, JTable row visibility, blood-group and status filters, date widget value handling, allocation validation, sample records and filtered aggregate CSV export. 56 assertions pass, including first-run and reopening behavior, no overwrite of existing records, and both demo-login autofill actions. GUI panels have also been rendered at desktop and compact sizes; final interactive JFrame and popup calendar checks should be performed on your own computer.

## GitHub submission

Create a new repository for the Java project. Do not overwrite the previous Python repository. Upload the contents of this folder, including `src`, `docs`, `test`, `.vscode`, `.gitignore` and this README. Do not upload `data` or `out`. The project includes a demo recording guide in docs.

For your assignment, submit your project description/diagrams PDF, Java GitHub repository link, and the unlisted YouTube demonstration link. Record the demonstration yourself, in your own voice.
