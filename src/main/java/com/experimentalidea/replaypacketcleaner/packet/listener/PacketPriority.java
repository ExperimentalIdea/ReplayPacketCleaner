/*
 * Copyright 2025 ExperimentalIdea
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 * */
package com.experimentalidea.replaypacketcleaner.packet.listener;

public enum PacketPriority {

    /// The LOWEST priority listeners run before all other priorities.
    LOWEST,

    /// LOW priority listeners run after LOWEST and before NORMAL.
    LOW,

    /// Default listener priority.
    /// NORMAL priority listeners run after LOW and before HIGH.
    NORMAL,

    /// HIGH priority listeners run after NORMAL and before HIGHEST.
    HIGH,

    /// HIGHEST priority listeners run after HIGH and before MONITOR.
    HIGHEST,

    /// MONITOR priority listeners run After all other priorities.
    /// Listeners on this priority should NOT modify packets.
    /// This priority is intended for monitoring the final state of a packet.
    MONITOR;

}
