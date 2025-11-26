package englishlearn.vocabularygame.vocabbuilder.utils

import android.util.Log
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec
import java.io.*

import java.io.File

fun encryptFile(inputFile: File, outputFile: File, password: String, salt: ByteArray, iv: ByteArray): Boolean {

    Log.d("Decryption", "Encryption Enter")
    try {
        val keySpec = PBEKeySpec(password.toCharArray(), salt, 65536, 256)
        val secretKeyFactory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val keyBytes = secretKeyFactory.generateSecret(keySpec).encoded
        val key = SecretKeySpec(keyBytes, "AES")

        val cipher = Cipher.getInstance("AES/CBC/PKCS5PADDING")
        cipher.init(Cipher.ENCRYPT_MODE, key, IvParameterSpec(iv))

        val fileBytes = inputFile.readBytes()
        val encryptedBytes = cipher.doFinal(fileBytes)

        // Write salt and iv to the beginning of the file
        val outputStream = FileOutputStream(outputFile)
        outputStream.write(salt)
        outputStream.write(iv)
        outputStream.write(encryptedBytes)
        outputStream.close()

        Log.d("Encryption", "Encryption successful. Output file path: ${outputFile.absolutePath}")

        return true
    } catch (e: Exception) {
        e.printStackTrace()
        Log.e("Encryption", "Encryption failed: ${e.message}")
        return false
    }
}

fun decryptFile(inputFile: File, outputFile: File, password: String, salt: ByteArray, iv: ByteArray): Boolean {

    Log.d("Decryption", "Decryption Enter")
    try {
        val keySpec = PBEKeySpec(password.toCharArray(), salt, 65536, 256)
        val secretKeyFactory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        Log.d("Decryption", "Decryption Enter 2")
        val keyBytes = secretKeyFactory.generateSecret(keySpec).encoded
        val key = SecretKeySpec(keyBytes, "AES")

        val cipher = Cipher.getInstance("AES/CBC/PKCS5PADDING")
        cipher.init(Cipher.DECRYPT_MODE, key, IvParameterSpec(iv))

        val encryptedBytes = inputFile.readBytes()
        val decryptedBytes = cipher.doFinal(encryptedBytes)

        val outputStream = FileOutputStream(outputFile)
        outputStream.write(decryptedBytes)
        outputStream.close()

        Log.d("Decryption", "Decryption successful")
        return true
    } catch (e: Exception) {
        e.printStackTrace()
        Log.e("Decryption", "Decryption failed: ${e.message}")
        return false
    }
}
