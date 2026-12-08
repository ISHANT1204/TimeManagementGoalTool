# Run the project on Windows with IntelliJ IDEA

1. Extract `TimeManagementGoalTool_Final.zip` to a normal folder (for example, `C:\Users\YourName\IdeaProjects\TimeManagementGoalTool`).
2. Open IntelliJ IDEA → **File → Open** → select the extracted project folder containing `pom.xml`.
3. Choose **Trust Project** if prompted, and allow Maven to import the project and download MySQL Connector/J.
4. Open MySQL Workbench and execute `database/schema.sql`.
5. In IntelliJ, open **Run → Edit Configurations** and create/select an **Application** configuration:
   - Main class: `app.Main`
   - Use classpath of module: the module created for this Maven project
   - Environment variables: `DB_USER=root;DB_PASSWORD=YOUR_MYSQL_PASSWORD`
6. Click Apply, then Run.

The password is entered only in the local run configuration. Do not add it to Java files, README, screenshots, or Git commits.

## Demo login

- Admin: `admin@gmail.com` / `admin123`
- User: `user@gmail.com` / `user123`

The application ensures these demo accounts exist. If your existing local database contains the earlier demo-user account, startup migrates it to the generic `User` account (`user@gmail.com` / `user123`) and preserves its existing goals and time records. Legacy plain-text passwords for other accounts are upgraded to PBKDF2 hashes after a successful login.

## If the database connection fails

- Confirm that MySQL Server is running.
- Confirm that the `time_management_db` database exists (run `database/schema.sql`).
- Check the spelling of the DB_USER and DB_PASSWORD environment variables.
- The default JDBC URL uses `localhost:3306`. Override it with DB_URL if your MySQL server uses a different host or port.
