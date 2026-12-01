# ORAPA BANK – CSE202 OOAD Banking System

JavaFX 21 + H2 database (JDBC), built in layers: View -> Controller -> Model -> DAO -> Database.

## Folder structure
```
src/main/java/bank/
  Main.java                  starts the app
  model/        Customer, Account (abstract), SavingsAccount, InvestmentAccount,
                ChequeAccount, Transaction, InterestBearing (interface)
  view/         Navigator, Ui, LoginView, RegisterView, DashboardView,
                OpenAccountView, TransactionView, HistoryView
  controller/   LoginController, CustomerController, AccountController, TransactionController
  dao/          DBConnection, CustomerDAO, AccountDAO, TransactionDAO
  exception/    BankException
  util/         SampleData (10 sample customers)
src/test/java/bank/  IntegrationTest, JavaFXTest
styles/app.css       all colours and the look of the screens (change colours here)
database/schema.sql  the three tables
lib/                 put the H2 jar here
```

## One-time setup
1. Download `h2-2.2.224.jar` from https://repo1.maven.org/maven2/com/h2database/h2/2.2.224/h2-2.2.224.jar and put it in the `lib` folder.
2. In `.vscode/settings.json` and `.vscode/launch.json`, make sure the JavaFX path matches where your SDK is.
3. Reload the VS Code window (Ctrl+Shift+P -> "Java: Clean Java Language Server Workspace").

## Run
* Run configuration **ORAPA BANK (run the app)**.
* The first start creates the database in `data/` and adds 10 sample customers.
  The sample customers have the passwords `001`, `002`, `003` ... `010` in the order below (first customer = 001) (usernames: tshepo, naledi, kagiso, lesedi, boitumelo, thabo, neo, mpho, onalenna, keabetswe).
* Run configuration **Integration Test** to run the test (it uses a temporary in-memory database).
* To start with an empty database, delete the `data` folder.

## New passwords / fresh database
The passwords are saved in the database the first time the app starts. If you already have a `data` folder,
close the app and delete the `data` folder once. The next start creates the database again with the new passwords.

## Run in GitHub Codespaces
1. On the repository page click Code -> Codespaces -> Create codespace on main (the first start installs JavaFX, wait for it to finish).
2. Integration test (no window needed): in the terminal run `bash run-tests.sh`.
3. The app: run `bash run-app.sh`, then open the Ports tab, click the globe next to port 6080 (Desktop) and
   log in with the password `vscode`. The ORAPA BANK window appears on that desktop.
