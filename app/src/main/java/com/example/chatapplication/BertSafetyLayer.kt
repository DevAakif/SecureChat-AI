package com.example.chatapplication

import android.content.Context
import android.util.Log
import org.tensorflow.lite.Interpreter
import java.io.BufferedReader
import java.io.FileInputStream
import java.io.InputStreamReader
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.channels.FileChannel

class BertSafetyLayer(context: Context) : SafetyService {
    private var interpreter: Interpreter? = null
    private val vocabData = HashMap<String, Int>()
    private val MAX_LEN = 512
    private val LOG_TAG = "TRAFFIC_LOG"

    init {
        try {
            val model = loadModelFile(context, "mobilebert.tflite")
            val options = Interpreter.Options()
            interpreter = Interpreter(model, options)

            loadVocab(context)
        } catch (e: Exception) {
            Log.e("BertSafety", "Error initializing model", e)
        }
    }

    private fun loadModelFile(context: Context, modelPath: String): java.nio.MappedByteBuffer {
        val fileDescriptor = context.assets.openFd(modelPath)
        val inputStream = FileInputStream(fileDescriptor.fileDescriptor)
        val fileChannel = inputStream.channel
        val startOffset = fileDescriptor.startOffset
        val declaredLength = fileDescriptor.declaredLength
        return fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength)
    }

    private fun loadVocab(context: Context) {
        try {
            context.assets.open("vocab.txt").use { stream ->
                BufferedReader(InputStreamReader(stream)).use { reader ->
                    var index = 0
                    reader.forEachLine { line ->
                        vocabData[line] = index++
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun analyzeText(text: String): String {
        Log.d(LOG_TAG, "BERT_LAYER_RECEIVED: $text")

        if (interpreter == null) return "Model Error"

        val inputIds = IntArray(MAX_LEN)
        val masks = IntArray(MAX_LEN)
        val segments = IntArray(MAX_LEN)

        val cleanText = text.lowercase().replace(Regex("([.,!?;:\"{}\\[\\]])"), " $1 ")
        val rawTokens = cleanText.split("\\s+".toRegex()).filter { it.isNotEmpty() }

        var index = 0

        inputIds[index] = vocabData["[CLS]"] ?: 101
        masks[index] = 1
        index++

        for (token in rawTokens) {
            if (index >= MAX_LEN - 1) break
            inputIds[index] = vocabData[token] ?: vocabData["[UNK]"] ?: 100
            masks[index] = 1
            index++
        }

        inputIds[index] = vocabData["[SEP]"] ?: 102
        masks[index] = 1

        val inputs = arrayOf(
            arrayOf(inputIds),
            arrayOf(masks),
            arrayOf(segments)
        )

        val outputBuffer = ByteBuffer.allocateDirect(8).order(ByteOrder.nativeOrder())
        val outputs = mapOf(0 to outputBuffer)

        interpreter?.runForMultipleInputsOutputs(inputs, outputs)

        val results = FloatArray(2)
        outputBuffer.rewind()
        outputBuffer.asFloatBuffer().get(results)

        return if (results[1] > results[0]) "HARMFUL" else "SAFE"
    }

    override fun shutdown() {
        interpreter?.close()
    }
}