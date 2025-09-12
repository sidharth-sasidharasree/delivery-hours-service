package deliveryhoursservice

import io.ktor.server.application.Application
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty

/**
 * Entry point for the application.
 *
 * Starts an embedded Netty server on port 8000 using the [module] function
 * to configure the Ktor application.
 *
 */
fun main() {
    embeddedServer(Netty, port = 8000, module = Application::module).start(wait = true)
}
