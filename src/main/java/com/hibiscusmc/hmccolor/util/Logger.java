package com.hibiscusmc.hmccolor.util;

import lombok.extern.slf4j.Slf4j;

@Slf4j(topic = "HMCColor")
public class Logger {

    public static void log(String message, Object... arguments) {
        if (log.isInfoEnabled()) {
            log.info(message, arguments);
        }
    }

    public static void warning(String message, Object... arguments) {
        if (log.isWarnEnabled()) {
            log.warn(message, arguments);
        }
    }

    public static void error(String message, Object... arguments) {
        if (log.isErrorEnabled()) {
            log.error(message, arguments);
        }
    }

    public static void error(String message, Throwable throwable) {
        if (log.isErrorEnabled()) {
            log.error(message, throwable);
        }
    }
}
