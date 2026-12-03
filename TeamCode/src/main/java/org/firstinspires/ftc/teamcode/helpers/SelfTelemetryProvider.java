package org.firstinspires.ftc.teamcode.helpers;

import androidx.annotation.NonNull;
import com.qualcomm.robotcore.hardware.HardwareMap;
import org.firstinspires.ftc.robotcore.external.Telemetry;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

public abstract class SelfTelemetryProvider {
    private final LinkedHashMap<String, Supplier<String>> selfTelemetry = new LinkedHashMap<>();

    public void displayTelemetry(String identifier, SelfTelemetryProvider linked) {
        selfTelemetry.put(identifier, ()->"[");
        for (Map.Entry<String, Supplier<String>> entry : linked.selfTelemetry.entrySet()) {
            selfTelemetry.put(entry.getKey(), () -> entry.getValue().get());
        }
        selfTelemetry.put("!!EMPTY-"+identifier, null);
    }

    public void displayTelemetry(String identifier, String line) {
        selfTelemetry.put(identifier, () -> line);
    }

    public void displayTelemetry(String identifier, Supplier<?> line) {
        selfTelemetry.put(identifier, () -> String.valueOf(line.get()));
    }

    public ArrayList<String> toStrings() {
        ArrayList<String> strings = new ArrayList<>();
        strings.add(getClass().getSimpleName() + " >\n");
        for (Map.Entry<String, Supplier<String>> entry : selfTelemetry.entrySet()) {
            if(entry.getKey().contains("!!EMPTY")) {
                strings.add("");
                continue;
            }
            strings.add(" ] " + entry.getKey() + ": " + entry.getValue().get());
        }
        return strings;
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
