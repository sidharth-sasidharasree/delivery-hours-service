# Delivery Hours Service
To calculate delivery hours based on intersection logic of venue hours and courier hours

## Development
Prerequisites:
* Docker Compose V2 (aka `docker compose` without the `-` in between)
* Make
* Java 21

### Essentials
Get everything up and running:
```shell
make start
```
or just:
```shell
./gradlew run
```

This starts our Delivery Hours Service and a [WireMock](https://wiremock.org/) container which acts as a mock for Venue Service and Courier Service.

You can access Delivery Hours Service from localhost via port 8000 and the external services via port 8080.

Bring everything down:
```shell
make stop
```

For convenience, there's also `make restart` which runs `stop` and `start`.

### Testing
You can run the tests with Gradle using:
```shell
make test
```

It doesn't matter whether you have the containers already running (i.e. if you have `make start` running in another shell window) or not, `make test` works either way.

### Linting
We are using `ktlint` for linting.

Run linter with:
```shell
make lint
```

To format everything run:
```shell
make format
```

## URLs
The urls that are accessible from localhost:
* Delivery Hours Service (our own service): http://localhost:8000 (e.g. http://localhost:8000/delivery-hours?city_slug=helsinki&venue_id=123)
* Courier Service (mocked): http://localhost:8080/courier-service (e.g. http://localhost:8080/courier-service/delivery-hours?city=helsinki)
    * Note that the mock is only configured for _helsinki_, the response is 404 for other cities
* Venue Service (mocked): http://localhost:8080/venue-service (e.g. http://localhost:8080/venue-service/venues/123/opening-hours)
    * Note that the mock is only configured for _123_, the response is 404 for other venue ids

## Continuous integration aka CI

There's a GitHub workflow (ci.yml) which runs linter for the whole codebase and the test suite on each push.
Make sure your implementation passes the CI before submitting your solution.
