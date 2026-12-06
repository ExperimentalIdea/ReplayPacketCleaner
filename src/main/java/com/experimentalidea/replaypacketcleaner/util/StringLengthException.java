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
package com.experimentalidea.replaypacketcleaner.util;

/**
 * A String Length Exception is thrown when decoding or encoding of a string exceeds the maximum length imposed by Minecraft's networking packet protocol.
 */
public class StringLengthException extends RuntimeException {

    public StringLengthException(String message) {
        super(message);
    }

    public StringLengthException() {
        super();
    }

    public StringLengthException(String message, Throwable cause) {
        super(message, cause);
    }

}
