# BloodLink V3 - Video demonstration guide

Use fictional records only. Explain in your own voice. Suggested duration: 8-10 minutes.

1. **Introduction:** Show the project title and the report. "Hello, I am Mahbuba Chowdhury Eity, ID 252-134-003. BloodLink redevelops my Python blood donation management project using Java Swing. It contains three main entities: Donor, BloodRequest and Donation."
2. **Design:** Show the ERD and class diagram. "Donation is the link entity. It stores donorId and requestId. All three model classes implement Serializable."
3. **Sign-in:** Run Main.java, show the split login screen. Create a normal user account and sign in. Add a fictional A+ donor and a matching A+ request of 1 unit. Show the popup calendar, JTable, search and blood-group/status filters. "Normal users can register donors and view their own request status."
4. **Admin:** Sign out then sign in with the README demo credentials. Show dashboard statistic cards, charts and recent requests. Use the donor registry to create and update a disposable record; delete it. 
5. **Matching:** Select the user's request in Matching center (oldest requests listed first); the donor list automatically filters to available same-group donors. Show the allocated and remaining units. Select a candidate, date and quantity 1; click Add match. In Blood requests, select the request and mark Completed once fully allocated. Sign in as the user again to show status and matched contact.
6. **Reports:** Sign in as admin. Show Reports & analytics with the requested, allocated and outstanding units. Filter by A+ and click Export CSV. Choose a local destination, then open the exported CSV. "The report contains aggregate data, not donor or patient contacts."
7. **Code:** Show Main.java (main, buildMenu and role-based page functions), ProjectData.java (first-run initialization without overwriting existing records), AppShell.java and Theme.java (custom styled Swing components), Donor.java, BloodRequest.java and Donation.java (the Serializable model classes), BloodGroup.java, Availability.java, RequestStatus.java (enums), FormPanel.java (JTable and filter), DatePicker.java (Date and popup calendar), DonorForm.java (JRadioButton, ButtonGroup and CRUD), DataStore.java (load/write/save, suggestions, allocated and remaining), Analytics.java (reports calculations and export).
8. **Persistence:** Close the application. In the project data folder show donors.dat, requests.dat and donations.dat. Reopen the app and verify your recorded data remains. "ObjectOutputStream writes objects and ObjectInputStream reads them back."
9. **Closing:** "This upgraded system meets the assignment requirements and demonstrates OOP, Java Swing, enums, dates, event handling, file serialization and data analytics. Thank you."

A brand-new installation automatically starts with 18 fictional donors, 12 fictional blood requests and 6 donation records. On a previous empty project, choose **Load sample records** while signed in as admin. That button works only if the three entity lists are empty.

Upload the recording to YouTube as Unlisted. Submit the PDF, GitHub repository link, and the video URL. Never put real medical data or private account credentials on GitHub or in the video.
