package com.live2ver.web.global.common.log;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public interface Loggable {
    default Logger getLog() { return LoggerFactory.getLogger(getClass()); }
}
