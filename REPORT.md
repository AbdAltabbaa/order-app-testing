# Testing Report

## 1. Defects found

- The first defect was that a quantity of zero was accepted. The unit test `zeroQuantityIsRejectedWithoutCallingGateway` exposed it. I fixed it by changing the validation condition from `quantity < 0` to `quantity <= 0`.
- The second defect was that a 10% discount was applied when the subtotal was exactly 100. The unit test `subtotalExactly100DoesNotReceiveDiscount` exposed it. I fixed it by changing the discount condition from `subtotal >= 100` to `subtotal > 100`.

## 2. Test execution times

- Unit tests: 0.746 seconds.
- API tests: 0.373 seconds.
- The faster level was: API Testing.

## 3. Why were these two testing levels selected?

I selected Unit Testing and API Testing. Unit tests check the business logic in isolation using JUnit 5 and Mockito. API tests check the REST endpoints by sending HTTP requests and checking both response status codes and response bodies. I had already completed a separate UI Testing project, so I selected two different levels for this assignment.

## 4. Why does the API job depend on the unit-tests job?

The API job runs only after the unit tests pass. This catches logic problems early and avoids spending time starting the backend and running API tests when the unit tests have already failed.

## 5. Changes needed for CI

The GitHub Actions workflow sets up Java 25 and Node.js, installs the Playwright test dependency, starts the Spring Boot backend for the API job, waits until the backend responds, and then runs the API tests. This makes the tests run in GitHub Actions instead of depending on services already running on my computer.

## 6. A failure observed during testing

I intentionally changed the order creation response status from 201 Created to 200 OK in the OrderController. The API test `valid order returns 201 with an id, status, and correct total` failed because it expected status code 201. I fixed the issue by changing the response status back to 201 Created. After pushing the fix, the GitHub Actions workflow passed successfully.