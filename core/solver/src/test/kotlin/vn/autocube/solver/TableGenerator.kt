package vn.autocube.solver

import java.io.File

object TableGenerator {
    @JvmStatic fun main(args: Array<String>) {
        val output = File(args.single())
        output.parentFile.mkdirs()
        val digest = TableCodec.write(Tables({}),output.outputStream())
        println("Generated ${output.name}: ${output.length()} bytes, uncompressed SHA-256=$digest")
    }
}
