package org.smrp.models;

import io.quarkus.jackson.JsonMapperBuilderCustomizer;

import jakarta.inject.Singleton;

import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper.Builder;


@Singleton 
public class PrettyPrintCustomizer implements JsonMapperBuilderCustomizer {

    @Override
    public void customize(Builder builder) {
        builder.enable(SerializationFeature.INDENT_OUTPUT);
    }
}
