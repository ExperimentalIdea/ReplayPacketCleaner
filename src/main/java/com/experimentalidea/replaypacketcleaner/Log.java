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
package com.experimentalidea.replaypacketcleaner;

import java.util.Objects;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.logging.*;

public class Log {


    private static Logger logger = Logger.getGlobal();

    protected static void setLogger(Logger logger) {
        if (logger != null) {
            Log.logger = logger;
        }
    }

    public static Logger getLogger() {
        return Log.logger;
    }


    public static void info(String msg) {
        Log.logger.info(msg);
    }

    public static void warning(String msg) {
        Log.logger.warning(msg);
    }

    public static void severe(String msg) {
        Log.logger.severe(msg);
    }

    public static void severe(String msg, Throwable throwable) {
        Log.logger.log(Level.SEVERE, msg, throwable);
    }



    public static class LogCollectionHandler extends Handler {

        /// When/if the queue is filled, the oldest log records are disregarded.
        public LogCollectionHandler(LinkedBlockingDeque<LogRecord> logQueue) {
            Objects.requireNonNull(logQueue, "logQueue cannot be null");
            this.logQueue = logQueue;
        }

        private final LinkedBlockingDeque<LogRecord> logQueue;
        private final SimpleFormatter formatter = new SimpleFormatter();


        @Override
        public void publish(LogRecord logRecord) {
            if (!this.logQueue.offer(logRecord)) {
                this.logQueue.pollFirst(); // remove oldest element.
                this.publish(logRecord);
            }
        }

        @Override
        public void flush() {
            // do nothing
        }

        @Override
        public void close() throws SecurityException {
            // do nothing
        }

    }

}
