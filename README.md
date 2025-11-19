# Spring Boot 4 Bean Registrar Demo

A demonstration of programmatic bean registration in Spring Boot 4 using the new `BeanRegistrar` interface introduced 
in Spring Framework 7.

## Overview

This project showcases how to dynamically register beans at runtime based on configuration properties. 
It demonstrates both the traditional `BeanDefinitionRegistryPostProcessor` approach and the modern `BeanRegistrar` 
interface, allowing you to compare and understand when to use each.

## The Problem

Traditional `@Bean` annotations work great for simple, static bean definitions. However, they become cumbersome when you need:

- **Dynamic bean creation** based on environment properties
- **Complex conditional logic** beyond what `@ConditionalOnProperty` offers
- **Loop-based registration** of multiple similar beans
- **Performance optimization** by avoiding unnecessary bean loading

## The Solution

Spring Framework 7 introduces the `BeanRegistrar` interface:

```java
public interface BeanRegistrar {
    void register(BeanRegistry registry, Environment environment);
}
```

This provides direct access to both the bean registry and environment, enabling intelligent, programmatic bean registration.

## Key Components

### MessageService Interface

```java
public interface MessageService {
    String getMessage();
    String getServiceType();
}
```

### MessageServiceRegistrar (Modern Approach)

The star of the show: a clean implementation of `BeanRegistrar`:

```java
public class MessageServiceRegistrar implements BeanRegistrar {
    @Override
    public void register(BeanRegistry registry, Environment env) {
        String messageType = env.getProperty("app.message-type", "email");

        switch (messageType.toLowerCase()) {
            case "email" -> registry.registerBean("messageService", EmailMessageService.class, spec -> spec
                    .description("Email message service registered via BeanRegistrar"));
            case "sms" -> registry.registerBean("messageService", SmsMessageService.class, spec -> spec
                    .description("SMS message service registered via BeanRegistrar"));
            default -> throw new IllegalArgumentException("Unknown message type: " + messageType);
        }
    }
}
```

### Configuration

Import the registrar in your configuration:

```java
@Configuration
@Import(MessageServiceRegistrar.class)
public class ModernConfig {
    // other bean definitions here
}
```

## Prerequisites

- **Java 25** or later
- **Maven 3.x**

## Running the Application

1. **Clone the repository**

2. **Build the project**
   ```bash
   ./mvnw clean install
   ```

3. **Run the application**
   ```bash
   ./mvnw spring-boot:run
   ```

4. **Test the endpoint**
   ```bash
   curl http://localhost:8080/api/messages
   ```

## Configuration

Configure the message service type in `application.yaml`:

```yaml
app:
  message-type: email  # or 'sms'
```

## API Usage

### GET /api/messages

Returns a message from the configured service implementation.

**Request:**
```bash
curl http://localhost:8080/api/messages
```

**Response (SMS):**
```json
{
    "message": "📱 SMS message sent at 2024-11-18T15:30:45.123456",
    "serviceType": "SMS"
}
```

**Response (Email):**
```json
{
    "message": "📧 Email message sent at 2024-11-18T15:30:45.123456",
    "serviceType": "EMAIL"
}
```

## Switching Implementations

Simply change the `app.message-type` property:

```yaml
# For Email
app:
  message-type: email

# For SMS
app:
  message-type: sms
```

The appropriate `MessageService` implementation will be registered automatically at startup.

## Traditional vs Modern Approach

This project includes both approaches for comparison:

### Traditional (`BeanDefinitionRegistryPostProcessor`)

```java
@Bean
static BeanDefinitionRegistryPostProcessor messageServicePostProcessor(Environment env) {
    return new BeanDefinitionRegistryPostProcessor() {
        @Override
        public void postProcessBeanDefinitionRegistry(BeanDefinitionRegistry registry) {
            String messageType = env.getProperty("app.message-type", "email");
            var beanDefinition = new GenericBeanDefinition();

            switch (messageType.toLowerCase()) {
                case "email" -> beanDefinition.setBeanClass(EmailMessageService.class);
                case "sms" -> beanDefinition.setBeanClass(SmsMessageService.class);
            }

            registry.registerBeanDefinition("messageService", beanDefinition);
        }
        // ...
    };
}
```

### Modern (`BeanRegistrar`)

```java
public class MessageServiceRegistrar implements BeanRegistrar {
    @Override
    public void register(BeanRegistry registry, Environment env) {
        String messageType = env.getProperty("app.message-type", "email");

        switch (messageType.toLowerCase()) {
            case "email" -> registry.registerBean("messageService", EmailMessageService.class,
                spec -> spec.description("Email message service"));
            case "sms" -> registry.registerBean("messageService", SmsMessageService.class,
                spec -> spec.description("SMS message service"));
        }
    }
}
```

The modern approach is cleaner, more readable, and provides better separation of concerns.

## When to Use BeanRegistrar

Use `BeanRegistrar` when you need:

- **Dynamic registration** - Beans determined by configuration or environment
- **Complex conditions** - Logic beyond simple property checks
- **Multiple similar beans** - Loop-based registration patterns
- **Performance optimization** - Load only what's needed
- **Clean separation** - Isolate registration logic from business logic

Stick with `@Bean` methods for straightforward, static bean definitions.

## Technology Stack

- **Spring Boot** 4.0.0-RC2
- **Spring Framework** 7
- **Java** 25
- **Maven** 3.x

## Resources

- [Blog Post: Programmatic Bean Registration in Spring Boot 4](https://www.danvega.dev/blog/programmatic-bean-registration)
- [Spring Framework Documentation](https://docs.spring.io/spring-framework/reference/)
- [Spring Boot Documentation](https://docs.spring.io/spring-boot/docs/current/reference/html/)
