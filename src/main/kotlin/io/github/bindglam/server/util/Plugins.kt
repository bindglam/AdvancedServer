package io.github.bindglam.server.util

import io.github.bindglam.server.AdvancedServer
import java.util.logging.Logger

val logger: Logger
    get() = AdvancedServer.instance.logger