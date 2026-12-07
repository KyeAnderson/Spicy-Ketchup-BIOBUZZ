package org.firstinspires.ftc.teamcode.helpers;

import androidx.annotation.NonNull;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public abstract class SelfTelemetryProvider {
    private final LinkedHashMap<String, Supplier<String>> selfTelemetry = new LinkedHashMap<>();
    public void telemetryNewLine() {
        selfTelemetry.put("!!EMPTY-" + (Math.random() * 10000), null);
    }

    public void displayTelemetry(String identifier, SelfTelemetryProvider linked) {
        selfTelemetry.put(identifier, ()->"[");
        for (Map.Entry<String, Supplier<String>> entry : linked.selfTelemetry.entrySet()) {
            selfTelemetry.put(entry.getKey(), () -> entry.getValue().get());
        }
        telemetryNewLine();
    }

    public void displayTelemetry(String identifier, String line) {
        selfTelemetry.put(identifier, () -> line);
    }

    public void displayTelemetry(String identifier, Supplier<?> line) {
        selfTelemetry.put(identifier, () -> String.valueOf(line.get()));
    }

    public List<String> toStrings() {
        return List.of(toString().split("\n"));
    }

    @NonNull
    @Override
    public String toString() {
        StringBuilder out = new StringBuilder(getClass().getSimpleName() + " >\n");
        for (Map.Entry<String, Supplier<String>> entry : selfTelemetry.entrySet()) {
            if(entry.getKey().contains("!!EMPTY")) {
                out.append("\n");
                continue;
            }
            out.append(" ] ").append(entry.getKey()).append(": ").append(entry.getValue().get()).append("\n");
        }
        return out.toString();
    }
}
