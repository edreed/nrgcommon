/*
  MIT License

  Copyright (c) 2026 Newport Robotics Group

  Permission is hereby granted, free of charge, to any person obtaining a copy
  of this software and associated documentation files (the "Software"), to deal
  in the Software without restriction, including without limitation the rights
  to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
  copies of the Software, and to permit persons to whom the Software is
  furnished to do so, subject to the following conditions:

  The above copyright notice and this permission notice shall be included in
  all copies or substantial portions of the Software.

  THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
  IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
  FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
  AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
  LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
  OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
  SOFTWARE.
*/
package com.nrg948.dashboard.data;

import java.util.LinkedHashMap;
import java.util.Map;
import org.wpilib.backend.NetworkTablesTelemetryBackend;
import org.wpilib.networktables.NetworkTableInstance;
import org.wpilib.telemetry.Telemetry;
import org.wpilib.telemetry.TelemetryLoggable;
import org.wpilib.telemetry.TelemetryRegistry;

/** A binding that binds a {@link TelemetryLoggable} to dashboard data updates. */
final class TelemetryLoggableBinding extends DataBinding {
  private static final Map<String, TelemetryLoggableBinding> loggables = new LinkedHashMap<>();

  static {
    // Register a NetworkTables backend for TelemetryRegistry so that dashboard data is published
    // under the "/Dashboard" root key rather than the default Telemetry root.
    TelemetryRegistry.registerBackend(
        "/Dashboard", new NetworkTablesTelemetryBackend(NetworkTableInstance.getDefault(), ""));
  }

  private final String topic;
  private final TelemetryLoggable loggable;

  /**
   * Constructs a TelemetryLoggableBinding with the specified topic and TelemetryLoggable.
   *
   * @param topic the topic associated with this binding
   * @param loggable the telemetry loggable to bind
   */
  TelemetryLoggableBinding(String topic, TelemetryLoggable loggable) {
    this.topic = topic;
    this.loggable = loggable;
  }

  @Override
  protected void enableSelf() {
    loggables.putIfAbsent(topic, this);
  }

  @Override
  protected void disableSelf() {
    loggables.remove(topic);
  }

  /** Logs the telemetry data for this binding. */
  void log() {
    Telemetry.log(topic, loggable);
  }

  /** Logs the telemetry data for all registered bindings. */
  static void logAll() {
    loggables.forEach((topic, binding) -> binding.log());
  }
}
