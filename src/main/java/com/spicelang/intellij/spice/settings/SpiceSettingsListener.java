/*
 * Copyright (c) 2022-2026 ChilliBits. All rights reserved.
 */

package com.spicelang.intellij.spice.settings;

import com.intellij.util.messages.Topic;

/**
 * Notified about changes of the Spice settings.
 */
public interface SpiceSettingsListener {

    @Topic.AppLevel
    Topic<SpiceSettingsListener> TOPIC = new Topic<>(SpiceSettingsListener.class);

    /**
     * Another Spice compiler is configured.
     */
    void compilerChanged();
}
