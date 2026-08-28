# Entrega — Carbon Tracker Service (EcoLogistics)

Microservicio REST para estimar emisiones de CO₂ de un viaje de transporte.  
Repositorio: [https://github.com/NikoMAR3/swntLab](https://github.com/NikoMAR3/swntLab)  
Rama de trabajo: `cursor/add-trip-co2-calculation-api`

Este documento reúne la **bitácora de prompts**, el **código fuente** (funciones y rutas), la **suite de pruebas** y una **reflexión crítica** sobre el uso de LLMs en este laboratorio.

---

## 1. Bitácora de prompts

Registro de los prompts principales utilizados al inicio del laboratorio y de las respuestas del LLM que marcaron la evolución del diseño y del código. El intercambio ocurrió en Cursor (modelo Grok 4.6). Los **Prompt 1** y **Prompt 2** se transcriben tal como se enviaron.

### Prompt 1 — Análisis previo (sin código)

**Prompt original (completo):**

> Antes de escribir código, analiza el problema en cinco pasos: identifica las entradas y unidades, define la fórmula y los supuestos, determina las validaciones necesarias, analiza los casos límite y propone la estructura de componentes. Presenta únicamente este resumen técnico verificable. No generes código todavía. Actúa como un ingeniero de software senior especializado en microservicios y APIs REST.
>
> Debes diseñar un microservicio llamado **Carbon Tracker Service** para la empresa de logística **EcoLogistics**.
>
> El objetivo del microservicio es calcular las emisiones estimadas de CO₂ de un viaje de transporte utilizando las siguientes variables:
>
> * Tipo de vehículo: Eléctrico, Diésel o Híbrido.
> * Peso de la carga en toneladas.
> * Distancia recorrida en kilómetros.
> * Factor de eficiencia del combustible o energía.
>
> Utiliza el siguiente stack tecnológico:
>
> * Java 21
> * Spring Boot
> * Spring Web
> * Maven
> * JUnit 5
> * Mockito
> * Bean Validation
>
> La aplicación debe seguir una arquitectura limpia, separando como mínimo las capas Controller, Service, DTO y Domain.
>
> El código generado debe cumplir con los principios de Clean Code y SOLID, especialmente Single Responsibility Principle y Dependency Inversion Principle.
>
> Además:
>
> * Utiliza nombres de variables y métodos descriptivos.
> * Evita código duplicado.
> * Evita números mágicos.
> * Mantén las clases con responsabilidades bien definidas.
> * Valida todos los datos recibidos.
> * Implementa un manejo adecuado de errores.
> * El código debe ser fácilmente testeable y extensible.
>
> Cuando no existan factores de emisión proporcionados por EcoLogistics, no los presentes como valores oficiales. Decláralos como parámetros configurables o como valores de ejemplo.
>
> El resultado del cálculo debe expresarse en kg de CO₂.
>
> Antes de generar código, debes analizar la lógica necesaria para realizar el cálculo. Antes de escribir cualquier línea de código, analiza el problema del Carbon Tracker Service siguiendo estas etapas:
>
> 1. Identifica todas las variables de entrada y sus unidades.
> 2. Define qué representa cada variable.
> 3. Propón la fórmula matemática necesaria para calcular las emisiones de CO₂.
> 4. Explica qué factores de emisión deben utilizarse para cada tipo de vehículo.
> 5. Determina cómo intervienen el peso de la carga, la distancia y el factor de eficiencia.
> 6. Define las validaciones necesarias para evitar datos incorrectos.
> 7. Identifica los casos límite, como distancia cero, carga cero, valores negativos o un tipo de vehículo inválido.
> 8. Propón brevemente las responsabilidades de las clases principales del microservicio.
> 9. Comprueba que las unidades utilizadas sean consistentes.
>
> No generes código todavía.
>
> Presenta únicamente un resumen técnico de la lógica, la fórmula, los supuestos, las validaciones y el diseño propuesto.
>
> Después de este análisis, espera una segunda instrucción antes de generar la implementación.

**Respuesta clave del LLM:**

- Entradas: `vehicleType`, `cargoWeightTonnes` (t), `distanceKm` (km), `efficiencyFactor` (adimensional); salida en **kg CO₂**.
- Fórmula propuesta (conservada en la implementación):

\[
E = d_{\mathrm{km}} \times \bigl( I_{\mathrm{base}}(v) + I_{\mathrm{carga}}(v) \times w_{\mathrm{t}} \bigr) \times \frac{1}{\eta}
\]

- El vehículo vacío **sí emite** (\(I_{\mathrm{base}}\)); la carga solo suma el término \(I_{\mathrm{carga}}\).
- Factores declarados como **ejemplos configurables**, no como valores oficiales.
- Capas: Controller, DTO, Service, Domain, puerto `EmissionIntensityCatalog`, configuración YAML, `@ControllerAdvice`.
- Chequeo dimensional: `km × (kg/km + kg/(t·km) × t) = kg CO₂`.

**Evolución:** este paso fijó la fórmula, las unidades y el mapa de clases. Evitó que el código naciera con un modelo solo `t·km` (que daría 0 kg con carga 0).

---

### Prompt 2 — Implementación completa

**Prompt original (completo):**

> A partir del análisis técnico realizado anteriormente, implementa el **Carbon Tracker Service** para EcoLogistics.
>
> Genera la implementación completa utilizando:
>
> * Java 21
> * Spring Boot
> * Maven
> * Spring Web
> * Bean Validation
> * JUnit 5
> * Mockito
>
> Sigue la arquitectura y las responsabilidades definidas en el análisis anterior.
>
> ### Requisitos de implementación
>
> 1. Crea un endpoint REST que permita solicitar el cálculo de emisiones.
> 2. Define un DTO para recibir como mínimo: tipo de vehículo, peso de la carga en toneladas, distancia recorrida en kilómetros, factor de eficiencia.
> 3. Define un DTO de respuesta que incluya: emisiones calculadas en kg de CO₂, tipo de vehículo utilizado, datos relevantes del cálculo.
> 4. Implementa la lógica de cálculo dentro de una capa `Service`, no dentro del `Controller`.
> 5. Utiliza un `enum` para representar los tipos de vehículo: `ELECTRICO`, `DIESEL`, `HIBRIDO`.
> 6. Implementa validaciones para impedir: valores negativos, datos obligatorios ausentes, tipos de vehículo inválidos, factores de eficiencia fuera del rango establecido.
> 7. Implementa un manejo consistente de errores HTTP, utilizando códigos como `400 Bad Request` cuando los datos de entrada sean inválidos.
> 8. Aplica los principios SOLID y Clean Code.
> 9. Evita números mágicos. Los factores de emisión deben estar encapsulados en una clase, configuración o componente apropiado para que puedan modificarse posteriormente.
> 10. No coloques lógica de negocio en el Controller.
> 11. Genera pruebas unitarias utilizando JUnit 5 y Mockito para verificar los principales escenarios del cálculo.
>
> ### Formato de entrega
>
> Genera el código organizado por archivos y muestra la ruta de cada archivo.
>
> Por ejemplo:
>
> `src/main/java/.../controller/CarbonController.java`
>
> `src/main/java/.../service/CarbonCalculationService.java`
>
> `src/main/java/.../dto/CarbonCalculationRequest.java`
>
> `src/main/java/.../dto/CarbonCalculationResponse.java`
>
> `src/main/java/.../domain/VehicleType.java`
>
> Después del código, explica brevemente cómo la implementación cumple con Clean Code y SOLID.
>
> No modifiques la fórmula definida en el análisis anterior sin explicar primero el motivo.

**Respuesta clave del LLM:**

- Proyecto Maven Spring Boot 3.4.5 en `IdeaProjects/carbon-tracker-service`.
- Endpoint `POST /api/v1/trips/emissions`.
- Enum en español (cambio de contrato respecto a `ELECTRIC`/`HYBRID` del análisis; **la fórmula no cambió**).
- Intensidades de ejemplo en `application.yml`.
- Rango de eficiencia encapsulado: \(\eta \in (0, 10]\).
- `mvn test` ejecutado con resultado exitoso.

**Evolución:** de diseño en papel a código ejecutable, con invariantes duplicadas en Bean Validation y en dominio.

---

### Prompt 3 — Rama, commit y push

**Intención:** crear rama `cursor/…`, commitear y publicar.

**Respuesta clave:** commit `9e0c823` (*Add Carbon Tracker REST API for estimated trip CO2 emissions.*) en `cursor/add-trip-co2-calculation-api`. El push falló: no había remoto `origin`.

---

### Prompt 4 — Push al repositorio del laboratorio

**Prompt:** *“https://github.com/NikoMAR3/swntLab.git do the push to that repo”*

**Respuesta clave:** se añadió `origin`, se configuró autenticación con GitHub CLI y se publicó la rama:

https://github.com/NikoMAR3/swntLab/tree/cursor/add-trip-co2-calculation-api

---

### Prompt 5 — Entregables de documentación (este archivo)

**Intención:** agregar bitácora, código fuente, suite de pruebas y reflexión crítica.

**Efecto:** se incorporó `ENTREGA.md` como artefacto de laboratorio, sin alterar la fórmula de cálculo.

---

## 2. Código fuente

El código vivo está bajo `src/main/java`. A continuación se documentan **rutas de API**, **funciones de cálculo** y el **listado completo** de archivos de producción.

### 2.1 Rutas de API

| Método | Ruta | Capa | Función |
|--------|------|------|---------|
| `POST` | `/api/v1/trips/emissions` | `CarbonController.calculateEmissions` | Recibe el DTO validado y delega en el servicio. **No calcula.** |

**Cuerpo de petición (JSON):** `vehicleType`, `cargoWeightTonnes`, `distanceKm`, `efficiencyFactor`.

**Cuerpo de respuesta (200):** `estimatedCo2Kg`, `unit` (`kg CO2`), tipo de vehículo, inputs del viaje e intensidades usadas (`baseIntensityKgPerKm`, `cargoIntensityKgPerTonneKm`).

**Errores:** `400 Bad Request` vía `GlobalExceptionHandler` (validación Bean Validation, JSON ilegible, enum inválido, invariantes de dominio).

Ejemplo de petición:

```http
POST /api/v1/trips/emissions
Content-Type: application/json

{
  "vehicleType": "DIESEL",
  "cargoWeightTonnes": 10,
  "distanceKm": 100,
  "efficiencyFactor": 1
}
```

Resultado esperado con factores de ejemplo: **132.000 kg CO₂**  
(\(100 \times (0.70 + 0.062 \times 10) / 1 = 132\)).

### 2.2 Funciones principales (flujo)

1. `CarbonController.calculateEmissions` — HTTP.
2. `CarbonCalculationService.calculate` — orquesta catálogo + calculador.
3. `ConfigurableEmissionIntensityCatalog.intensitiesFor` — lee factores de configuración.
4. `TripEmissionCalculator.calculate` — aplica la fórmula.
5. `TripEmissionInput` / `DomainInvariants` — rechazan datos no físicos.
6. `GlobalExceptionHandler` — mapea fallos a HTTP 400.

### 2.3 Inventario de archivos de producción

| Ruta | Responsabilidad |
|------|-----------------|
| `src/main/java/com/ecologistics/carbontracker/CarbonTrackerApplication.java` | Arranque Spring Boot |
| `.../controller/CarbonController.java` | Ruta REST |
| `.../service/CarbonCalculationService.java` | Caso de uso |
| `.../dto/CarbonCalculationRequest.java` | Contrato de entrada + Bean Validation |
| `.../dto/CarbonCalculationResponse.java` | Contrato de salida |
| `.../dto/ApiErrorResponse.java` | Error HTTP |
| `.../domain/VehicleType.java` | Enum `ELECTRICO`, `DIESEL`, `HIBRIDO` |
| `.../domain/CalculationConstraints.java` | Constantes (sin números mágicos) |
| `.../domain/DomainInvariants.java` | Invariantes de dominio |
| `.../domain/TripEmissionInput.java` | Entrada tipada |
| `.../domain/EmissionIntensities.java` | \(I_{\mathrm{base}}\), \(I_{\mathrm{carga}}\) |
| `.../domain/EmissionIntensityCatalog.java` | Puerto (DIP) |
| `.../domain/TripEmissionCalculator.java` | Fórmula |
| `.../domain/EmissionEstimate.java` | Resultado de dominio |
| `.../config/EmissionIntensityProperties.java` | Binding YAML |
| `.../config/ConfigurableEmissionIntensityCatalog.java` | Adapter de factores |
| `.../config/DomainConfiguration.java` | Bean del calculador |
| `.../exception/GlobalExceptionHandler.java` | Errores 400 |
| `src/main/resources/application.yml` | Factores de **ejemplo** |
| `pom.xml` | Java 21, Spring Web, Validation, Test |

### 2.4 Código completo de producción

#### `CarbonTrackerApplication.java`

```java
package com.ecologistics.carbontracker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

import com.ecologistics.carbontracker.config.EmissionIntensityProperties;

@SpringBootApplication
@EnableConfigurationProperties(EmissionIntensityProperties.class)
public class CarbonTrackerApplication {

    public static void main(String[] args) {
        SpringApplication.run(CarbonTrackerApplication.class, args);
    }
}
```

#### `CarbonController.java`

```java
package com.ecologistics.carbontracker.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecologistics.carbontracker.dto.CarbonCalculationRequest;
import com.ecologistics.carbontracker.dto.CarbonCalculationResponse;
import com.ecologistics.carbontracker.service.CarbonCalculationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/trips")
public class CarbonController {

    private final CarbonCalculationService carbonCalculationService;

    public CarbonController(CarbonCalculationService carbonCalculationService) {
        this.carbonCalculationService = carbonCalculationService;
    }

    @PostMapping("/emissions")
    public ResponseEntity<CarbonCalculationResponse> calculateEmissions(
            @Valid @RequestBody CarbonCalculationRequest request) {
        CarbonCalculationResponse response = carbonCalculationService.calculate(request);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
```

#### `CarbonCalculationService.java`

```java
package com.ecologistics.carbontracker.service;

import org.springframework.stereotype.Service;

import com.ecologistics.carbontracker.domain.CalculationConstraints;
import com.ecologistics.carbontracker.domain.EmissionEstimate;
import com.ecologistics.carbontracker.domain.EmissionIntensities;
import com.ecologistics.carbontracker.domain.EmissionIntensityCatalog;
import com.ecologistics.carbontracker.domain.TripEmissionCalculator;
import com.ecologistics.carbontracker.domain.TripEmissionInput;
import com.ecologistics.carbontracker.dto.CarbonCalculationRequest;
import com.ecologistics.carbontracker.dto.CarbonCalculationResponse;

@Service
public class CarbonCalculationService {

    private final EmissionIntensityCatalog emissionIntensityCatalog;
    private final TripEmissionCalculator tripEmissionCalculator;

    public CarbonCalculationService(
            EmissionIntensityCatalog emissionIntensityCatalog,
            TripEmissionCalculator tripEmissionCalculator) {
        this.emissionIntensityCatalog = emissionIntensityCatalog;
        this.tripEmissionCalculator = tripEmissionCalculator;
    }

    public CarbonCalculationResponse calculate(CarbonCalculationRequest request) {
        TripEmissionInput input = new TripEmissionInput(
                request.vehicleType(),
                request.cargoWeightTonnes(),
                request.distanceKm(),
                request.efficiencyFactor());
        EmissionIntensities intensities = emissionIntensityCatalog.intensitiesFor(input.vehicleType());
        EmissionEstimate estimate = tripEmissionCalculator.calculate(input, intensities);
        return toResponse(estimate);
    }

    private static CarbonCalculationResponse toResponse(EmissionEstimate estimate) {
        return new CarbonCalculationResponse(
                estimate.estimatedCo2Kg(),
                CalculationConstraints.RESULT_UNIT,
                estimate.vehicleType(),
                estimate.cargoWeightTonnes(),
                estimate.distanceKm(),
                estimate.efficiencyFactor(),
                estimate.intensities().baseKgPerKm(),
                estimate.intensities().cargoKgPerTonneKm());
    }
}
```

#### `CarbonCalculationRequest.java`

```java
package com.ecologistics.carbontracker.dto;

import java.math.BigDecimal;

import com.ecologistics.carbontracker.domain.CalculationConstraints;
import com.ecologistics.carbontracker.domain.VehicleType;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public record CarbonCalculationRequest(
        @NotNull(message = "vehicleType is required")
        VehicleType vehicleType,

        @NotNull(message = "cargoWeightTonnes is required")
        @DecimalMin(value = CalculationConstraints.MIN_CARGO_WEIGHT_TONNES, inclusive = true,
                message = "cargoWeightTonnes must be greater than or equal to "
                        + CalculationConstraints.MIN_CARGO_WEIGHT_TONNES)
        BigDecimal cargoWeightTonnes,

        @NotNull(message = "distanceKm is required")
        @DecimalMin(value = CalculationConstraints.MIN_DISTANCE_KM_EXCLUSIVE, inclusive = false,
                message = "distanceKm must be greater than " + CalculationConstraints.MIN_DISTANCE_KM_EXCLUSIVE)
        BigDecimal distanceKm,

        @NotNull(message = "efficiencyFactor is required")
        @DecimalMin(value = CalculationConstraints.MIN_EFFICIENCY_FACTOR_EXCLUSIVE, inclusive = false,
                message = "efficiencyFactor must be greater than "
                        + CalculationConstraints.MIN_EFFICIENCY_FACTOR_EXCLUSIVE)
        @DecimalMax(value = CalculationConstraints.MAX_EFFICIENCY_FACTOR, inclusive = true,
                message = "efficiencyFactor must be less than or equal to "
                        + CalculationConstraints.MAX_EFFICIENCY_FACTOR)
        BigDecimal efficiencyFactor
) {
}
```

#### `CarbonCalculationResponse.java`

```java
package com.ecologistics.carbontracker.dto;

import java.math.BigDecimal;

import com.ecologistics.carbontracker.domain.VehicleType;

public record CarbonCalculationResponse(
        BigDecimal estimatedCo2Kg,
        String unit,
        VehicleType vehicleType,
        BigDecimal cargoWeightTonnes,
        BigDecimal distanceKm,
        BigDecimal efficiencyFactor,
        BigDecimal baseIntensityKgPerKm,
        BigDecimal cargoIntensityKgPerTonneKm
) {
}
```

#### `ApiErrorResponse.java`

```java
package com.ecologistics.carbontracker.dto;

import java.time.Instant;
import java.util.List;

public record ApiErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message,
        List<String> details
) {
}
```

#### `VehicleType.java`

```java
package com.ecologistics.carbontracker.domain;

public enum VehicleType {
    ELECTRICO,
    DIESEL,
    HIBRIDO
}
```

#### `CalculationConstraints.java`

```java
package com.ecologistics.carbontracker.domain;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

public final class CalculationConstraints {

    public static final String MIN_CARGO_WEIGHT_TONNES = "0.0";
    public static final String MIN_DISTANCE_KM_EXCLUSIVE = "0.0";
    public static final String MIN_EFFICIENCY_FACTOR_EXCLUSIVE = "0.0";
    public static final String MAX_EFFICIENCY_FACTOR = "10.0";

    public static final BigDecimal MIN_CARGO_WEIGHT = new BigDecimal(MIN_CARGO_WEIGHT_TONNES);
    public static final BigDecimal MIN_DISTANCE_EXCLUSIVE = new BigDecimal(MIN_DISTANCE_KM_EXCLUSIVE);
    public static final BigDecimal MIN_EFFICIENCY_EXCLUSIVE = new BigDecimal(MIN_EFFICIENCY_FACTOR_EXCLUSIVE);
    public static final BigDecimal MAX_EFFICIENCY = new BigDecimal(MAX_EFFICIENCY_FACTOR);

    public static final int RESULT_DECIMAL_SCALE = 3;
    public static final RoundingMode RESULT_ROUNDING_MODE = RoundingMode.HALF_UP;
    public static final MathContext CALCULATION_MATH_CONTEXT = MathContext.DECIMAL64;

    public static final String RESULT_UNIT = "kg CO2";

    private CalculationConstraints() {
    }
}
```

#### `DomainInvariants.java`

```java
package com.ecologistics.carbontracker.domain;

import java.math.BigDecimal;

final class DomainInvariants {

    private DomainInvariants() {
    }

    static void requireNonNegative(BigDecimal value, String fieldName) {
        if (value.signum() < 0) {
            throw new IllegalArgumentException(fieldName + " must be greater than or equal to zero");
        }
    }

    static void requireStrictlyPositive(BigDecimal value, String fieldName) {
        if (value.signum() <= 0) {
            throw new IllegalArgumentException(fieldName + " must be greater than zero");
        }
    }

    static void requireEfficiencyInRange(BigDecimal efficiencyFactor) {
        if (efficiencyFactor.compareTo(CalculationConstraints.MIN_EFFICIENCY_EXCLUSIVE) <= 0
                || efficiencyFactor.compareTo(CalculationConstraints.MAX_EFFICIENCY) > 0) {
            throw new IllegalArgumentException(
                    "efficiencyFactor must be greater than "
                            + CalculationConstraints.MIN_EFFICIENCY_FACTOR_EXCLUSIVE
                            + " and less than or equal to "
                            + CalculationConstraints.MAX_EFFICIENCY_FACTOR);
        }
    }
}
```

#### `TripEmissionInput.java`

```java
package com.ecologistics.carbontracker.domain;

import java.math.BigDecimal;
import java.util.Objects;

public record TripEmissionInput(
        VehicleType vehicleType,
        BigDecimal cargoWeightTonnes,
        BigDecimal distanceKm,
        BigDecimal efficiencyFactor
) {

    public TripEmissionInput {
        Objects.requireNonNull(vehicleType, "vehicleType is required");
        Objects.requireNonNull(cargoWeightTonnes, "cargoWeightTonnes is required");
        Objects.requireNonNull(distanceKm, "distanceKm is required");
        Objects.requireNonNull(efficiencyFactor, "efficiencyFactor is required");
        DomainInvariants.requireNonNegative(cargoWeightTonnes, "cargoWeightTonnes");
        DomainInvariants.requireStrictlyPositive(distanceKm, "distanceKm");
        DomainInvariants.requireEfficiencyInRange(efficiencyFactor);
    }
}
```

#### `EmissionIntensities.java`

```java
package com.ecologistics.carbontracker.domain;

import java.math.BigDecimal;
import java.util.Objects;

public record EmissionIntensities(BigDecimal baseKgPerKm, BigDecimal cargoKgPerTonneKm) {

    public EmissionIntensities {
        Objects.requireNonNull(baseKgPerKm, "baseKgPerKm is required");
        Objects.requireNonNull(cargoKgPerTonneKm, "cargoKgPerTonneKm is required");
        if (baseKgPerKm.signum() < 0) {
            throw new IllegalArgumentException("baseKgPerKm must be greater than or equal to zero");
        }
        if (cargoKgPerTonneKm.signum() < 0) {
            throw new IllegalArgumentException("cargoKgPerTonneKm must be greater than or equal to zero");
        }
    }
}
```

#### `EmissionIntensityCatalog.java`

```java
package com.ecologistics.carbontracker.domain;

public interface EmissionIntensityCatalog {

    EmissionIntensities intensitiesFor(VehicleType vehicleType);
}
```

#### `TripEmissionCalculator.java`

```java
package com.ecologistics.carbontracker.domain;

import java.math.BigDecimal;

/**
 * E = distanceKm * (I_base + I_cargo * cargoTonnes) / efficiencyFactor
 */
public class TripEmissionCalculator {

    public EmissionEstimate calculate(TripEmissionInput input, EmissionIntensities intensities) {
        BigDecimal cargoContribution = intensities.cargoKgPerTonneKm()
                .multiply(input.cargoWeightTonnes(), CalculationConstraints.CALCULATION_MATH_CONTEXT);
        BigDecimal intensityPerKilometre = intensities.baseKgPerKm()
                .add(cargoContribution, CalculationConstraints.CALCULATION_MATH_CONTEXT);
        BigDecimal unroundedEstimate = input.distanceKm()
                .multiply(intensityPerKilometre, CalculationConstraints.CALCULATION_MATH_CONTEXT)
                .divide(input.efficiencyFactor(), CalculationConstraints.CALCULATION_MATH_CONTEXT);
        BigDecimal estimatedCo2Kg = unroundedEstimate.setScale(
                CalculationConstraints.RESULT_DECIMAL_SCALE,
                CalculationConstraints.RESULT_ROUNDING_MODE);

        return new EmissionEstimate(
                input.vehicleType(),
                input.cargoWeightTonnes(),
                input.distanceKm(),
                input.efficiencyFactor(),
                intensities,
                estimatedCo2Kg);
    }
}
```

#### `EmissionEstimate.java`

```java
package com.ecologistics.carbontracker.domain;

import java.math.BigDecimal;

public record EmissionEstimate(
        VehicleType vehicleType,
        BigDecimal cargoWeightTonnes,
        BigDecimal distanceKm,
        BigDecimal efficiencyFactor,
        EmissionIntensities intensities,
        BigDecimal estimatedCo2Kg
) {
}
```

#### `EmissionIntensityProperties.java`

```java
package com.ecologistics.carbontracker.config;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.Map;

import org.springframework.boot.context.properties.ConfigurationProperties;

import com.ecologistics.carbontracker.domain.VehicleType;

@ConfigurationProperties(prefix = "carbon-tracker")
public class EmissionIntensityProperties {

    private Map<VehicleType, IntensityValues> intensities = new EnumMap<>(VehicleType.class);

    public Map<VehicleType, IntensityValues> getIntensities() {
        return intensities;
    }

    public void setIntensities(Map<VehicleType, IntensityValues> intensities) {
        this.intensities = intensities;
    }

    public static class IntensityValues {

        private BigDecimal baseKgPerKm;
        private BigDecimal cargoKgPerTonneKm;

        public BigDecimal getBaseKgPerKm() {
            return baseKgPerKm;
        }

        public void setBaseKgPerKm(BigDecimal baseKgPerKm) {
            this.baseKgPerKm = baseKgPerKm;
        }

        public BigDecimal getCargoKgPerTonneKm() {
            return cargoKgPerTonneKm;
        }

        public void setCargoKgPerTonneKm(BigDecimal cargoKgPerTonneKm) {
            this.cargoKgPerTonneKm = cargoKgPerTonneKm;
        }
    }
}
```

#### `ConfigurableEmissionIntensityCatalog.java`

```java
package com.ecologistics.carbontracker.config;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

import org.springframework.stereotype.Component;

import com.ecologistics.carbontracker.domain.EmissionIntensities;
import com.ecologistics.carbontracker.domain.EmissionIntensityCatalog;
import com.ecologistics.carbontracker.domain.VehicleType;

@Component
public class ConfigurableEmissionIntensityCatalog implements EmissionIntensityCatalog {

    private final Map<VehicleType, EmissionIntensities> intensitiesByVehicleType;

    public ConfigurableEmissionIntensityCatalog(EmissionIntensityProperties properties) {
        this.intensitiesByVehicleType = toDomainMap(properties);
    }

    @Override
    public EmissionIntensities intensitiesFor(VehicleType vehicleType) {
        EmissionIntensities intensities = intensitiesByVehicleType.get(vehicleType);
        if (intensities == null) {
            throw new IllegalStateException("No emission intensities configured for vehicle type " + vehicleType);
        }
        return intensities;
    }

    private static Map<VehicleType, EmissionIntensities> toDomainMap(EmissionIntensityProperties properties) {
        Map<VehicleType, EmissionIntensities> mapped = new EnumMap<>(VehicleType.class);
        properties.getIntensities().forEach((vehicleType, values) -> {
            Objects.requireNonNull(values.getBaseKgPerKm(), "baseKgPerKm is required for " + vehicleType);
            Objects.requireNonNull(values.getCargoKgPerTonneKm(), "cargoKgPerTonneKm is required for " + vehicleType);
            mapped.put(vehicleType, new EmissionIntensities(values.getBaseKgPerKm(), values.getCargoKgPerTonneKm()));
        });
        return Map.copyOf(mapped);
    }
}
```

#### `DomainConfiguration.java`

```java
package com.ecologistics.carbontracker.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ecologistics.carbontracker.domain.TripEmissionCalculator;

@Configuration
public class DomainConfiguration {

    @Bean
    public TripEmissionCalculator tripEmissionCalculator() {
        return new TripEmissionCalculator();
    }
}
```

#### `GlobalExceptionHandler.java`

```java
package com.ecologistics.carbontracker.exception;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.ecologistics.carbontracker.dto.ApiErrorResponse;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;

import jakarta.validation.ConstraintViolationException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleMethodArgumentNotValid(MethodArgumentNotValidException exception) {
        List<String> details = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.toList());
        return badRequest("Request validation failed", details);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiErrorResponse> handleConstraintViolation(ConstraintViolationException exception) {
        List<String> details = exception.getConstraintViolations().stream()
                .map(violation -> violation.getPropertyPath() + ": " + violation.getMessage())
                .collect(Collectors.toList());
        return badRequest("Request validation failed", details);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorResponse> handleUnreadableMessage(HttpMessageNotReadableException exception) {
        String message = "Malformed JSON request";
        if (exception.getCause() instanceof InvalidFormatException invalidFormatException
                && invalidFormatException.getTargetType() != null
                && invalidFormatException.getTargetType().isEnum()) {
            message = "Invalid vehicleType. Allowed values: ELECTRICO, DIESEL, HIBRIDO";
        }
        return badRequest(message, List.of());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiErrorResponse> handleIllegalArgument(IllegalArgumentException exception) {
        return badRequest(exception.getMessage(), List.of());
    }

    private static ResponseEntity<ApiErrorResponse> badRequest(String message, List<String> details) {
        ApiErrorResponse body = new ApiErrorResponse(
                Instant.now(),
                HttpStatus.BAD_REQUEST.value(),
                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                message,
                details);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }
}
```

#### `application.yml`

```yaml
server:
  port: 8080

# Intensities below are EXAMPLE values for local/dev use.
# They are not official EcoLogistics emission factors.
carbon-tracker:
  intensities:
    ELECTRICO:
      base-kg-per-km: 0.08
      cargo-kg-per-tonne-km: 0.010
    DIESEL:
      base-kg-per-km: 0.70
      cargo-kg-per-tonne-km: 0.062
    HIBRIDO:
      base-kg-per-km: 0.45
      cargo-kg-per-tonne-km: 0.040
```

#### `pom.xml`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.4.5</version>
        <relativePath/>
    </parent>

    <groupId>com.ecologistics</groupId>
    <artifactId>carbon-tracker-service</artifactId>
    <version>1.0.0-SNAPSHOT</version>
    <name>Carbon Tracker Service</name>
    <description>Estimated CO2 emissions for EcoLogistics transport trips</description>

    <properties>
        <java.version>21</java.version>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
```

Ejecución local:

```bash
mvn spring-boot:run
```

---

## 3. Suite de pruebas

Las pruebas unitarias y de capa web validan cálculo, orquestación y contrato HTTP. Ejecutar:

```bash
mvn test
```

En la implementación, `mvn test` terminó con código de salida 0.

| Archivo | Qué valida |
|---------|------------|
| `src/test/java/.../domain/TripEmissionCalculatorTest.java` | Fórmula por tipo de vehículo, \(\eta=2\) (mitad de \(E\)), carga 0, linealidad con distancia, rechazos de dominio |
| `src/test/java/.../service/CarbonCalculationServiceTest.java` | Mockito sobre el catálogo; el servicio no inventa factores |
| `src/test/java/.../controller/CarbonControllerTest.java` | `200` en petición válida; `400` si faltan campos, carga negativa, distancia 0, tipo inválido, \(\eta > 10\) |

### 3.1 `TripEmissionCalculatorTest.java`

```java
package com.ecologistics.carbontracker.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class TripEmissionCalculatorTest {

    private TripEmissionCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new TripEmissionCalculator();
    }

    @Test
    void calculatesDieselTripWithReferenceEfficiency() {
        EmissionEstimate estimate = calculator.calculate(
                input(VehicleType.DIESEL, "10", "100", "1"),
                dieselIntensities());

        assertEquals(new BigDecimal("132.000"), estimate.estimatedCo2Kg());
        assertEquals(VehicleType.DIESEL, estimate.vehicleType());
    }

    @Test
    void halvesEmissionsWhenEfficiencyFactorIsTwo() {
        EmissionEstimate estimate = calculator.calculate(
                input(VehicleType.DIESEL, "10", "100", "2"),
                dieselIntensities());

        assertEquals(new BigDecimal("66.000"), estimate.estimatedCo2Kg());
    }

    @Test
    void usesOnlyBaseIntensityWhenCargoIsZero() {
        EmissionEstimate estimate = calculator.calculate(
                input(VehicleType.DIESEL, "0", "100", "1"),
                dieselIntensities());

        assertEquals(new BigDecimal("70.000"), estimate.estimatedCo2Kg());
    }

    @Test
    void calculatesElectricTrip() {
        EmissionEstimate estimate = calculator.calculate(
                input(VehicleType.ELECTRICO, "10", "100", "1"),
                new EmissionIntensities(new BigDecimal("0.08"), new BigDecimal("0.010")));

        assertEquals(new BigDecimal("18.000"), estimate.estimatedCo2Kg());
    }

    @Test
    void calculatesHybridTrip() {
        EmissionEstimate estimate = calculator.calculate(
                input(VehicleType.HIBRIDO, "10", "100", "1"),
                new EmissionIntensities(new BigDecimal("0.45"), new BigDecimal("0.040")));

        assertEquals(new BigDecimal("85.000"), estimate.estimatedCo2Kg());
    }

    @ParameterizedTest
    @EnumSource(VehicleType.class)
    void scalesLinearlyWithDistance(VehicleType vehicleType) {
        EmissionIntensities intensities = new EmissionIntensities(new BigDecimal("0.50"), new BigDecimal("0.020"));
        EmissionEstimate shortTrip = calculator.calculate(input(vehicleType, "5", "50", "1"), intensities);
        EmissionEstimate longTrip = calculator.calculate(input(vehicleType, "5", "100", "1"), intensities);

        assertEquals(0, longTrip.estimatedCo2Kg().compareTo(shortTrip.estimatedCo2Kg().multiply(new BigDecimal("2"))));
    }

    @Test
    void rejectsNonPositiveDistanceOnInput() {
        assertThrows(IllegalArgumentException.class,
                () -> input(VehicleType.DIESEL, "1", "0", "1"));
    }

    @Test
    void rejectsNegativeCargoOnInput() {
        assertThrows(IllegalArgumentException.class,
                () -> input(VehicleType.DIESEL, "-1", "10", "1"));
    }

    @Test
    void rejectsEfficiencyOutsideEstablishedRange() {
        assertThrows(IllegalArgumentException.class,
                () -> input(VehicleType.DIESEL, "1", "10", "0"));
        assertThrows(IllegalArgumentException.class,
                () -> input(VehicleType.DIESEL, "1", "10", "10.1"));
    }

    private static TripEmissionInput input(
            VehicleType vehicleType,
            String cargo,
            String distance,
            String efficiency) {
        return new TripEmissionInput(
                vehicleType,
                new BigDecimal(cargo),
                new BigDecimal(distance),
                new BigDecimal(efficiency));
    }

    private static EmissionIntensities dieselIntensities() {
        return new EmissionIntensities(new BigDecimal("0.70"), new BigDecimal("0.062"));
    }
}
```

### 3.2 `CarbonCalculationServiceTest.java`

```java
package com.ecologistics.carbontracker.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ecologistics.carbontracker.domain.EmissionIntensities;
import com.ecologistics.carbontracker.domain.EmissionIntensityCatalog;
import com.ecologistics.carbontracker.domain.TripEmissionCalculator;
import com.ecologistics.carbontracker.domain.VehicleType;
import com.ecologistics.carbontracker.dto.CarbonCalculationRequest;
import com.ecologistics.carbontracker.dto.CarbonCalculationResponse;

@ExtendWith(MockitoExtension.class)
class CarbonCalculationServiceTest {

    @Mock
    private EmissionIntensityCatalog emissionIntensityCatalog;

    private CarbonCalculationService carbonCalculationService;

    @BeforeEach
    void setUp() {
        carbonCalculationService = new CarbonCalculationService(
                emissionIntensityCatalog,
                new TripEmissionCalculator());
    }

    @Test
    void orchestratesCatalogLookupAndCalculation() {
        when(emissionIntensityCatalog.intensitiesFor(VehicleType.DIESEL))
                .thenReturn(new EmissionIntensities(new BigDecimal("0.70"), new BigDecimal("0.062")));

        CarbonCalculationRequest request = new CarbonCalculationRequest(
                VehicleType.DIESEL,
                new BigDecimal("10"),
                new BigDecimal("100"),
                new BigDecimal("1"));

        CarbonCalculationResponse response = carbonCalculationService.calculate(request);

        assertEquals(new BigDecimal("132.000"), response.estimatedCo2Kg());
        assertEquals("kg CO2", response.unit());
        assertEquals(VehicleType.DIESEL, response.vehicleType());
        assertEquals(new BigDecimal("0.70"), response.baseIntensityKgPerKm());
        assertEquals(new BigDecimal("0.062"), response.cargoIntensityKgPerTonneKm());
        verify(emissionIntensityCatalog).intensitiesFor(VehicleType.DIESEL);
    }

    @Test
    void usesElectricIntensitiesFromCatalog() {
        when(emissionIntensityCatalog.intensitiesFor(VehicleType.ELECTRICO))
                .thenReturn(new EmissionIntensities(new BigDecimal("0.08"), new BigDecimal("0.010")));

        CarbonCalculationResponse response = carbonCalculationService.calculate(new CarbonCalculationRequest(
                VehicleType.ELECTRICO,
                new BigDecimal("10"),
                new BigDecimal("100"),
                new BigDecimal("1")));

        assertEquals(new BigDecimal("18.000"), response.estimatedCo2Kg());
        verify(emissionIntensityCatalog).intensitiesFor(any());
    }
}
```

### 3.3 `CarbonControllerTest.java`

```java
package com.ecologistics.carbontracker.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.ecologistics.carbontracker.domain.VehicleType;
import com.ecologistics.carbontracker.dto.CarbonCalculationRequest;
import com.ecologistics.carbontracker.dto.CarbonCalculationResponse;
import com.ecologistics.carbontracker.service.CarbonCalculationService;

@WebMvcTest(CarbonController.class)
class CarbonControllerTest {

    private static final String EMISSIONS_PATH = "/api/v1/trips/emissions";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CarbonCalculationService carbonCalculationService;

    @Test
    void returnsCalculatedEmissionsForValidRequest() throws Exception {
        when(carbonCalculationService.calculate(any(CarbonCalculationRequest.class)))
                .thenReturn(new CarbonCalculationResponse(
                        new BigDecimal("132.000"),
                        "kg CO2",
                        VehicleType.DIESEL,
                        new BigDecimal("10"),
                        new BigDecimal("100"),
                        new BigDecimal("1"),
                        new BigDecimal("0.70"),
                        new BigDecimal("0.062")));

        mockMvc.perform(post(EMISSIONS_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "vehicleType": "DIESEL",
                                  "cargoWeightTonnes": 10,
                                  "distanceKm": 100,
                                  "efficiencyFactor": 1
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estimatedCo2Kg").value(132.000))
                .andExpect(jsonPath("$.unit").value("kg CO2"))
                .andExpect(jsonPath("$.vehicleType").value("DIESEL"));
    }

    @Test
    void returnsBadRequestWhenRequiredFieldsAreMissing() throws Exception {
        mockMvc.perform(post(EMISSIONS_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verify(carbonCalculationService, never()).calculate(any());
    }

    @Test
    void returnsBadRequestForNegativeCargo() throws Exception {
        mockMvc.perform(post(EMISSIONS_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "vehicleType": "DIESEL",
                                  "cargoWeightTonnes": -1,
                                  "distanceKm": 100,
                                  "efficiencyFactor": 1
                                }
                                """))
                .andExpect(status().isBadRequest());

        verify(carbonCalculationService, never()).calculate(any());
    }

    @Test
    void returnsBadRequestForZeroDistance() throws Exception {
        mockMvc.perform(post(EMISSIONS_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "vehicleType": "HIBRIDO",
                                  "cargoWeightTonnes": 2,
                                  "distanceKm": 0,
                                  "efficiencyFactor": 1
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void returnsBadRequestForInvalidVehicleType() throws Exception {
        mockMvc.perform(post(EMISSIONS_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "vehicleType": "GASOLINA",
                                  "cargoWeightTonnes": 2,
                                  "distanceKm": 50,
                                  "efficiencyFactor": 1
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid vehicleType. Allowed values: ELECTRICO, DIESEL, HIBRIDO"));
    }

    @Test
    void returnsBadRequestWhenEfficiencyFactorExceedsRange() throws Exception {
        mockMvc.perform(post(EMISSIONS_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "vehicleType": "ELECTRICO",
                                  "cargoWeightTonnes": 2,
                                  "distanceKm": 50,
                                  "efficiencyFactor": 10.1
                                }
                                """))
                .andExpect(status().isBadRequest());
    }
}
```

---

## 4. Reflexión crítica

Usar un LLM en este laboratorio aceleró el paso de un enunciado ambiguo (tipo de vehículo, toneladas, kilómetros y “factor de eficiencia”) a un modelo con unidades verificables, capas SOLID y una API REST con validación y pruebas, algo que a mano habría costado más iteraciones de scaffolding Maven/Spring. El prompt de **análisis sin código** fue la decisión más útil: obligó a explicitar supuestos (viaje vacío, factores no oficiales, \(\eta\) como divisor) antes de generar clases, y redujo el riesgo de incrustar números mágicos presentados como factores “reales” de EcoLogistics. El riesgo principal es tratar la salida como autoridad científica o de negocio: el modelo puede proponer intensidades plausibles que **no** están validadas con GLEC/GHG Protocol, puede alinear de más el diseño con el enunciado (por ejemplo el tope \(\eta \le 10\)) sin evidencia empírica, y puede dar una falsa sensación de corrección si las pruebas solo reproducen los ejemplos que el propio LLM inventó. En un cálculo de CO₂ eso no es un detalle: publicar kg estimados sin revisar fórmula, alcance (CO₂ vs CO₂e, tank-to-wheel vs well-to-wheel) y procedencia de factores podría informar mal a una operación logística. El LLM es un acelerador de ingeniería; la responsabilidad de las cifras y del modelo de emisiones sigue siendo humana.
