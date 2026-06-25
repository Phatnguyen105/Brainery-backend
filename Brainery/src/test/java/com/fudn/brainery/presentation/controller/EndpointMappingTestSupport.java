package com.fudn.brainery.presentation.controller;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.regex.Pattern;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

abstract class EndpointMappingTestSupport {

    private static final Pattern PATH_VARIABLE = Pattern.compile("\\{[^}/]+}");

    protected void assertEndpointMappings(Class<?> controllerClass, Endpoint... expectedEndpoints) {
        assertThat(controllerClass.isAnnotationPresent(RestController.class))
                .describedAs(controllerClass.getSimpleName() + " should be a REST controller")
                .isTrue();
        assertThat(controllerEndpoints(controllerClass))
                .describedAs(controllerClass.getSimpleName() + " endpoint mappings")
                .contains(expectedEndpoints);
    }

    protected Endpoint endpoint(String method, String path) {
        return new Endpoint(method, normalizePath(path));
    }

    private Set<Endpoint> controllerEndpoints(Class<?> controllerClass) {
        Set<Endpoint> endpoints = new LinkedHashSet<>();
        Set<String> basePaths = requestMappingPaths(controllerClass.getAnnotation(RequestMapping.class));
        for (Method method : controllerClass.getDeclaredMethods()) {
            addMethodEndpoints(endpoints, basePaths, method.getAnnotation(GetMapping.class), RequestMethod.GET);
            addMethodEndpoints(endpoints, basePaths, method.getAnnotation(PostMapping.class), RequestMethod.POST);
            addMethodEndpoints(endpoints, basePaths, method.getAnnotation(PutMapping.class), RequestMethod.PUT);
            addMethodEndpoints(endpoints, basePaths, method.getAnnotation(PatchMapping.class), RequestMethod.PATCH);
            addMethodEndpoints(endpoints, basePaths, method.getAnnotation(DeleteMapping.class), RequestMethod.DELETE);
            addRequestMappingEndpoints(endpoints, basePaths, method.getAnnotation(RequestMapping.class));
        }
        return endpoints;
    }

    private void addMethodEndpoints(
            Set<Endpoint> endpoints,
            Set<String> basePaths,
            Annotation mapping,
            RequestMethod requestMethod
    ) {
        if (mapping == null) {
            return;
        }
        for (String basePath : basePaths) {
            for (String methodPath : mappingPaths(mapping)) {
                endpoints.add(new Endpoint(requestMethod.name(), normalizePath(joinPaths(basePath, methodPath))));
            }
        }
    }

    private void addRequestMappingEndpoints(Set<Endpoint> endpoints, Set<String> basePaths, RequestMapping mapping) {
        if (mapping == null || mapping.method().length == 0) {
            return;
        }
        for (RequestMethod requestMethod : mapping.method()) {
            for (String basePath : basePaths) {
                for (String methodPath : requestMappingPaths(mapping)) {
                    endpoints.add(new Endpoint(requestMethod.name(), normalizePath(joinPaths(basePath, methodPath))));
                }
            }
        }
    }

    private Set<String> requestMappingPaths(RequestMapping requestMapping) {
        if (requestMapping == null) {
            return Set.of("");
        }
        return nonEmptyPaths(requestMapping.path().length > 0 ? requestMapping.path() : requestMapping.value());
    }

    private Set<String> mappingPaths(Annotation mapping) {
        String[] paths = annotationAttribute(mapping, "path");
        if (paths.length == 0) {
            paths = annotationAttribute(mapping, "value");
        }
        return nonEmptyPaths(paths);
    }

    private String[] annotationAttribute(Annotation annotation, String attributeName) {
        try {
            return (String[]) annotation.annotationType().getMethod(attributeName).invoke(annotation);
        } catch (ReflectiveOperationException exception) {
            return new String[0];
        }
    }

    private Set<String> nonEmptyPaths(String[] paths) {
        if (paths.length == 0) {
            return Set.of("");
        }
        return new LinkedHashSet<>(Arrays.asList(paths));
    }

    private String joinPaths(String basePath, String methodPath) {
        String joined = (basePath + "/" + methodPath).replace("\\", "/").replaceAll("/{2,}", "/");
        if (!joined.startsWith("/")) {
            joined = "/" + joined;
        }
        if (joined.length() > 1 && joined.endsWith("/")) {
            joined = joined.substring(0, joined.length() - 1);
        }
        return joined;
    }

    private String normalizePath(String path) {
        return PATH_VARIABLE.matcher(path).replaceAll("{}");
    }

    protected record Endpoint(String method, String path) {
    }
}
