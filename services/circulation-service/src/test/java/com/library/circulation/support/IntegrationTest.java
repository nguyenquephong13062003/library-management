package com.library.circulation.support;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;

/** Full application with real containers. All tests share one context, so they must not clash. */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest(properties = "library.jobs.enabled=false")
@AutoConfigureMockMvc
@Import({TestcontainersConfig.class, ApiClient.class, FakeLibraryServices.class})
public @interface IntegrationTest {}
