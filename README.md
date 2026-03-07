# Quiz App using Spring Boot

## Overview

This is the backend implementation for a quiz app, using REST API.
The app allows users to register, view quizzes, solve quizzes, post a new quiz, delete their own quiz.
It is recommended to test the backend using [Postman](https://www.postman.com/).

The app is built using Spring Boot, with the dependencies:
* **Spring Web MVC** for the web server and the REST controller logic.
* **Spring Data JPA** and **H2 database** for the ORM logic between Java class and the embedded database.
* **Spring Security** for user authentication and authorization.

## How to run

After cloning this repository, you can run the server:

* On Linux:

    ```shell
    ./gradlew bootRun
    ```
* On Windows:

    ```shell
    .\gradlew.bat bootRun
    ```

* Or use the GUI on your IDE (VSCode, Intellij,...)

Then you can begin testing the API at `http://localhost:8080/`, using Postman for example.

## API endpoints

Every endpoint requires authentication, except for the endpoint for registering new account. The authentication used is
Basic HTTP, where the user resend the encoded username and password for each request. Here, the user's email is used as
an username.

1. `POST /api/register`: Let user create a new account.
    * Allow unauthenticated access, so that new user can register.
    * **Request body:** Accept JSON body with field `email` and `password` for the new account.
    * The email must has valid format, and the password is at least 5 characters.
    * Example body:
        ```json
        {
            "email": "hello@hcmut.edu.vn",
            "password": "i-love-hcmut"
        }
        ```

2. `GET /api/quizzes`: Retrieve every quizzes on the server, page by page.
    * **Request parameter:** `page` for the page number

3. `GET /api/quizzes/{id}`: Retrieve the quiz by its id number.
    * **Path variable:** `id` for the id of the quiz stored in the database.
    * If quiz with id does not exist, response with 404.

4. `POST /api/quizzes`: Upload a new quiz to the server database.
    * **Request body:** Accept JSON body with fields: `title` for quiz's title, `text` for the question, `options` for the
      list of choices, `answer` for the list of correct choices.
    * Example body:
        ```json
        {
            "title": "Top failure rate",
            "text": "Which ones are the top 2 classes with the highest rate of failed students?",
            "options": ["calculus 2", "linear algebra", "physic 1", "Marx-Lenin philosophy"],
            "answer": [0, 2]
        }
        ```
5. `POST /api/quizzes/{id}/solve`: Allow user to attempt to solve a quiz.
    * **Path variable:** `id` for the id of the quiz stored in the database.
    * **Request body:** Accept JSON body with field `answer` for list of user's choice.
    * If the answer is correct, the quiz is now considered solved by the user.
    * If quiz with id does not exist, response with 404.
    * Example body:
        ```json
        {
            "answer": [1, 2, 3]
        }
        ```

6. `GET /api/quizzes/completed`: Get the list of current user's completed quizzes, page by page.
    * **Request parameter:** `page` for the page number

7. `DELETE /api/quizzes/{id}`: Delete a quiz of current user.
    * **Path variable:** `id` for the id of the quiz stored in the database.
    * The quiz can only be successfully deleted if it belongs to the user sending the request.
    * If quiz with id does not exist, response with 404.

## Class structure

1. Controller
    * `Quiz2Application`: Where the Spring Boot server start
    * `QuizController`: The REST controller that handle route mapping
2. Data
    * `Quiz`, `QuizRepository`: The Java ORM class and repository representing the `quiz` table in the database, which stores quizzes uploaded by users.
    * `QuizUser`, `QuizUserRepository`: The Java ORM class and repository representing the `quiz_user` table in the database, which stores user's information.
    * `SolvedQuiz`, `SolvedQuizRepository`: The Java ORM class and repository representing the `solved_quiz` table in the database, which stores information about user's solved quiz (a user can solve a quiz multiple times).
3. Security
    * `SecurityConfig`: Handle authorization for API endpoints.
    * `QuizUserAdapter`, `QuizUserDetaildServiceImpl`: Adapter class for `QuizUser` to align with Spring Security format.

## Examples with Postman

* Creating a new account:
    ![Register](images/register.png)

* Get quiz with id 1 (need Basic Auth):
    ![Get quiz](images/get_quiz.png)

* Post a new quiz (need Basic Auth):
    ![Post quiz](images/post_quiz.png)

* Solve a quiz whose id is 1 (need Basic Auth):
    ![Solve quiz](images/post_solve.png)

