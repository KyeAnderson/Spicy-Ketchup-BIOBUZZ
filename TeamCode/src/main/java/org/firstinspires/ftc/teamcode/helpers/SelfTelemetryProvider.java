package org.firstinspires.ftc.teamcode.helpers;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public abstract class SelfTelemetryProvider {
    private final LinkedHashMap<String, Supplier<String>> selfTelemetry = new LinkedHashMap<>();
    private int emptyLineCounter = 0;

    public void telemetryNewLine() {
        selfTelemetry.put("!!EMPTY-" + (emptyLineCounter++), null);
    }

    public void displayTelemetry(String identifier, SelfTelemetryProvider linked) {
        selfTelemetry.put(identifier, () -> "[");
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
        List<String> lines = new ArrayList<>(selfTelemetry.size() + 1);
        lines.add(getClass().getSimpleName() + " >");
        for (Map.Entry<String, Supplier<String>> entry : selfTelemetry.entrySet()) {
            if (entry.getKey().startsWith("!!EMPTY")) {
                lines.add("");
                continue;
            }
            Supplier<String> supplier = entry.getValue();
            String value = supplier != null ? supplier.get() : "";
            lines.add(" ] " + entry.getKey() + ": " + value);
        }
        return lines;
    }

    @NonNull
    @Override
    public String toString() {
        StringBuilder out = new StringBuilder();
        List<String> lines = toStrings();
        for (String line : lines) {
            out.append(line).append("\n");
        }
        return out.toString();
    }
}
