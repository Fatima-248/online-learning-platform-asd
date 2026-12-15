# Online Learning Platform (Advanced Software Design - Individual Project)

Console application where students enroll in courses, pay, and follow their enrollment status.

## Requirements
JDK 11 or newer (tested with JDK 21). No external libraries.

## Build (from the project root)
Linux / macOS:

    mkdir out
    javac -d out $(find src -name "*.java")

Windows (PowerShell):

    mkdir out
    javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName

## Windows scripts (project root)
    compile.bat   compile the sources into out
    run.bat       run the application (compiles first if out is missing)
    test.bat      run the 34 tests (compiles first if out is missing)

## Run the application
    java -cp out com.asd.learning.app.Main

Menu: browse the catalogue, enroll (choose add-ons and a discount), pay, start and finish.
Sample coupon: WELCOME50. The wallet starts with 150.0; the bank limit is 5000.

## Run the tests
    java -cp out com.asd.learning.test.TestRunner

## Project structure
    src/com/asd/learning/
    ├── model/       Course, CourseModule, Lesson, Student, Enrollment, CourseItem
    ├── strategy/    Strategy   - discount rules (student, coupon, none)
    ├── observer/    Observer   - enrollment status notifications
    ├── decorator/   Decorator  - course add-ons (certificate, live support, materials)
    ├── payment/     Adapter    - bank gateway adapted to PaymentProcessor (+ external/ legacy class)
    ├── facade/      Facade     - EnrollmentFacade (enroll, pay, startLearning, finish)
    ├── app/         Main       - interactive console menu
    └── test/        TestRunner - tests for every pattern

## Repository
https://github.com/Fatima-248/online-learning-platform-asd
