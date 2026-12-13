package com.cohobby.support;

import com.cohobby.service.DevTokenService;
import org.mockito.Mockito;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.beans.factory.support.RootBeanDefinition;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.context.annotation.ImportBeanDefinitionRegistrar;
import org.springframework.core.type.AnnotationMetadata;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.stereotype.Service;
import org.springframework.util.ClassUtils;

/**
 * Registers a Mockito mock for every {@code @Service} in com.cohobby.service except
 * DevTokenService, which the security tests use for real. A scan instead of a list of classes, so
 * that a story that adds a service does not break the tests that load every controller.
 */
class MockServices implements ImportBeanDefinitionRegistrar {

    @Override
    public void registerBeanDefinitions(AnnotationMetadata importingClass, BeanDefinitionRegistry registry) {
        var scanner = new ClassPathScanningCandidateComponentProvider(false);
        scanner.addIncludeFilter(new AnnotationTypeFilter(Service.class));
        for (BeanDefinition candidate : scanner.findCandidateComponents(DevTokenService.class.getPackageName())) {
            Class<?> service = ClassUtils.resolveClassName(
                    candidate.getBeanClassName(), getClass().getClassLoader());
            if (service != DevTokenService.class) {
                registerMock(registry, service);
            }
        }
    }

    private static <T> void registerMock(BeanDefinitionRegistry registry, Class<T> service) {
        registry.registerBeanDefinition(
                service.getName(), new RootBeanDefinition(service, () -> Mockito.mock(service)));
    }
}
