# Vehicle Availability Service

## Overview

This repository keeps as an example a technical test I originally built for another company and later decided to preserve here because I liked the exercise and the resulting solution.

The original statement was about building a Spring Boot microservice that consumed an external endpoint returning the available mobility resources for a given map area, defined by two coordinates, and filtered to a specific set of operators.

The goal of the service is to poll that provider every 1 to 2 minutes, detect changes between consecutive snapshots, identify newly available vehicles and vehicles that are no longer available, and expose the current state through `/vehicles`.

## Challenge Questions

### How scalable is the proposed solution?

For the scope of this challenge, the solution is enough. It is simple, easy to understand and should handle a good number of vehicles without problem.

Because the application only polls the external provider at fixed intervals and keeps the latest data in memory, the cost of processing is low and the design remains simple.

That said, this approach is better suited to be used for a single instance and a moderate data volume than to a large scale environment.

### What future problems could present?

The first problem would appear if the number of vehicles or areas grew much more. In that case, fetching and comparing the results on every cycle wouldn’t be a cheap operation.

Another weak point is running more than one instance at the same time. Since the state is only stored in memory, each instance would end up building its own snapshot instead of sharing one.

The service also starts from zero after a restart. Since nothing is persisted, any snapshot already collected would be lost and will get rebuilt when the next poll succeeds.

### If any were identified, what alternative solutions would you propose to fix them?

If this had to deal with a much larger number of vehicles, or if it had to run in several instances, I would probably move the current state to a shared store like Redis. That would make the behavior more consistent.

Another possible step would be to separate the polling process from the API. One component could focus on fetching and updating to the latest state, and the API would just read and expose the actual state.

I did not include those changes here because they weren't necessary for the scope of this exercise. For this challenge, I think that keeping the solution in a single service made more sense.

## API Documentation

- Swagger UI: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- OpenAPI specification: [openapi.json](src/api/openapi.json)

## Running Locally

The repository does not include any real third-party endpoint configuration.

To run the polling flow, point the service to a local mock or to your own provider using environment variables:

- `VEHICLE_RESOURCES_BASE_URL`
- `VEHICLE_RESOURCES_PATH`
- `VEHICLE_RESOURCES_LOWER_LEFT_LAT_LON`
- `VEHICLE_RESOURCES_UPPER_RIGHT_LAT_LON`
- `VEHICLE_RESOURCES_USER_AGENT`

Polling is disabled by default in `application.yaml` so the application can be shared safely without calling any external provider by accident.

Example using a local mock:

```powershell
$env:VEHICLE_RESOURCES_BASE_URL="http://localhost:8089"
$env:VEHICLE_RESOURCES_PATH="/external-api/resources"
.\mvnw spring-boot:run -Dspring-boot.run.arguments="--vehicle.polling.enabled=true"
```

Example requests once the application is running:

`curl` against the embedded mock provider:

```bash
curl -H "User-Agent: vehicle-availability-service/1.0" "http://localhost:8089/external-api/resources?lowerLeftLatLon=40.4168,-3.7038&upperRightLatLon=40.4268,-3.6938&companyZoneIds=100,101,102"
```

`curl` against the microservice API:

```bash
curl "http://localhost:8080/vehicles"
```

## WireMock

The original external API used during the challenge has been replaced in this repository with an embedded WireMock-based provider.

This mock reproduces the expected contract and the general polling behavior of the original integration, so the service can be executed and tested as if it were calling a real provider.

The replacement was made to keep the project shareable without exposing the real endpoint, authentication details, company-specific identifiers or any data provided by the company that originally shared access to that API.

Because of that, the project preserves the integration flow and the application behavior, while avoiding publishing confidential connection details or third-party business data.

## Architecture

The application follows a simple polling flow:

- The scheduler runs every 90 seconds.
- The configured external provider is called using `WebClient`.
- The provider response is mapped into the internal `Vehicle` model.
- The new data is compared with the current data.
- From that comparison, the service detects which vehicles were added and which ones were removed.
- The store is updated with the latest result.
- The `/vehicles` endpoint returns a list with the available vehicles.

![Architecture Diagram](src/api/vehicle-availability-architecture.svg)

## Testing

The tests are created to test the full application using different approaches in function of what the class needed.

- Unit tests cover focused parts such as the store, the change detection logic, the scheduler and the error handler.
- Integration tests are used for the external client and the controller.
- The external client integration test uses a reduced Spring test configuration so it doesn't load the whole application.
- The mock provider config integration test also uses a limited test configuration focused on the WireMock setup.

JaCoCo is configured to enforce a minimum instruction coverage of 80%. The current suite is above that threshold, with 98.10% instruction coverage.

## Notes

Some warnings which are related to Netty and JVM internal APIs could appear when running the application. These are caused by some dependencies, and they shouldn't affect functionality.
