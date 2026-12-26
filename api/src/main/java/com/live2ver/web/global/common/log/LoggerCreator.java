package com.live2ver.web.global.common.log;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public abstract class LoggerCreator {
    protected final Logger log = LoggerFactory.getLogger(getClass());
}
