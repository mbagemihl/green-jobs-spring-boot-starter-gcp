# Green Jobs Spring Boot Starter

A Spring Boot Kotlin library that ensures non-critical background jobs (e.g., Spring Batch) only run when the share of renewable energy in a specific GCP region is high enough.

Built with **Kotlin**, **Spring Boot 3**, and aligned with **Hexagonal Architecture** and **12-Factor App** principles.

## Features

- **Spring Batch Integration:** A ready-to-use `JobExecutionListener` to halt batch jobs if energy is not green.
- **AOP Based Checks:** An easy-to-use `@GreenJob` annotation to restrict the execution of any Spring Bean method.
- **Flexible & Configurable:** Use properties or environment variables to define your GCP region, acceptable renewable energy threshold, and the underlying Energy API.
- **Loose Coupling:** The core domain logic is independent of the framework.

## Installation

Since this library is not published to Maven Central, you can build and publish it to your local Maven repository (`~/.m2/repository`):

```bash
# Clone this repository and run:
./gradlew publishToMavenLocal
```

Then, include it in the `build.gradle.kts` of your consumer application:

```kotlin
dependencies {
    implementation("dev.green.jobs:green-jobs-spring-boot-starter:0.0.1-SNAPSHOT")
}
```

## Configuration

Configure the library using `application.yml` or `application.properties` in your consumer Spring Boot application. It strictly follows the 12-Factor app configuration pattern.

```yaml
green:
  jobs:
    enabled: true                    # Set to false to disable green checks
    gcp-region: europe-west3         # The GCP region executing the job
    minimum-renewable-percentage: 50 # Minimum threshold (0-100)
    api:
      url: https://api.example.green/v1/energy-mix # URL serving your energy mix JSON
      key: YOUR_API_KEY              # Optional API Key
```

Alternatively, use Environment Variables:
```bash
GREEN_JOBS_ENABLED=true
GREEN_JOBS_GCP_REGION=europe-west3
GREEN_JOBS_MINIMUM_RENEWABLE_PERCENTAGE=70
GREEN_JOBS_API_URL=https://api.yourprovider.com
```

### Energy API Contract

The default `RestEnergyDataAdapter` expects the designated API endpoint to handle GET requests with a `region` query parameter and return a JSON response containing `renewablePercentage`:

**Request:** `GET https://api.example.green/v1/energy-mix?region=europe-west3`
**Response:**
```json
{
  "region": "europe-west3",
  "renewablePercentage": 85
}
```

*Note: You can implement your own `EnergyDataProvider` bean to override this standard REST adapter if your chosen provider (e.g., ElectricityMaps) has a different schema.*

## Usage

### 1. Spring Batch: `GreenJobExecutionListener`

If you are using Spring Batch, you can inject the auto-configured `GreenJobExecutionListener` to prevent batch jobs from starting if the energy is not sufficiently green.

```kotlin
import dev.green.jobs.application.batch.GreenJobExecutionListener
import org.springframework.batch.core.Job
import org.springframework.batch.core.Step
import org.springframework.batch.core.job.builder.JobBuilder
import org.springframework.batch.core.repository.JobRepository
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class BatchConfig {

    @Bean
    fun myGreenBatchJob(
        jobRepository: JobRepository,
        greenJobExecutionListener: GreenJobExecutionListener,
        step1: Step
    ): Job {
        return JobBuilder("myGreenBatchJob", jobRepository)
            // Add the listener here:
            .listener(greenJobExecutionListener)
            .start(step1)
            .build()
    }
}
```

### 2. AOP Annotation: `@GreenJob`

To protect standard methods (e.g., a scheduled `@Scheduled` job or a simple service method), annotate the method with `@GreenJob`. 

Before the method starts, the library will verify the energy mix and throw an `IllegalStateException` if the renewable energy percentage in the configured region is below the threshold.

```kotlin
import dev.green.jobs.application.annotation.GreenJob
import org.springframework.stereotype.Service

@Service
class VideoProcessingService {

    @GreenJob
    fun processVideoQueue() {
        // This will only run if the energy mix is green enough!
        println("Processing heavy video conversions...")
    }
}
```

## Architecture

This library is built strictly with **Hexagonal Architecture** (Ports & Adapters):

- `dev.green.jobs.domain`: Pure Kotlin codebase containing the Core Use Cases (`GreenJobCheckerUseCase`) and Models (`GcpRegion`, `EnergyMix`). No framework dependencies here.
- `dev.green.jobs.application`: The Inbound Adapters exposing the domain logic to the outside (Spring Batch Listener, AOP Aspect).
- `dev.green.jobs.adapter.out`: The Outbound Adapters connecting to infrastructure (`RestEnergyDataAdapter`).

## License

MIT License
