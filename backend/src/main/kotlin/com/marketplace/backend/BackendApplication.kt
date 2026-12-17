package com.marketplace.backend

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.context.annotation.Configuration
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer
import java.io.File

@SpringBootApplication
class BackendApplication

fun main(args: Array<String>) {
	runApplication<BackendApplication>(*args)
}

@Configuration
class WebConfig : WebMvcConfigurer {
	override fun addResourceHandlers(registry: ResourceHandlerRegistry) {

		val uploadsDir = File(System.getProperty("user.dir"), "uploads").absoluteFile
		uploadsDir.mkdirs()
		val location = "file:" + uploadsDir.absolutePath.replace('\\', '/') + "/"
		registry.addResourceHandler("/uploads/**")
			.addResourceLocations(location)
	}
}
