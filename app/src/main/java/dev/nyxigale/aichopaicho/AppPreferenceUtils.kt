package dev.nyxigale.aichopaicho

import android.annotation.SuppressLint
import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec




object AppPreferenceUtils {
    private const val PREFS_NAME = "app_preferences"

    private const val KEY_CURRENCY_CODE = "currency_code"
    private const val KEY_LANGUAGE_CODE = "language_code"
    private const val KEY_ANALYTICS_ENABLED = "analytics_enabled"
    private const val KEY_ONBOARDING_COMPLETED = "onboarding_completed"

    private const val DEFAULT_CURRENCY = "NPR"
    private const val DEFAULT_LANGUAGE = "en"

    private const val KEY_HIDE_AMOUNTS = "hide_amounts_enabled"

    private const val KEY_SECURITY_ENABLED = "security_enabled"
    private const val KEY_PIN = "security_pin"
    private const val KEY_BIOMETRIC_ENABLED = "biometric_enabled"

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun isSecurityEnabled(context: Context): Boolean {
        return getPrefs(context).getBoolean(KEY_SECURITY_ENABLED, false)
    }

    fun setSecurityEnabled(context: Context, enabled: Boolean) {
        getPrefs(context).edit {
            putBoolean(KEY_SECURITY_ENABLED, enabled)
        }
    }

    private const val KEY_PIN_SALT = "security_pin_salt"

    fun hasPin(context: Context): Boolean {
        return getPrefs(context).getString(KEY_PIN, null) != null
    }

    private fun hashPin(pin: String, salt: String): String {
        val saltBytes = Base64.decode(salt, Base64.NO_WRAP)
        val spec = PBEKeySpec(pin.toCharArray(), saltBytes, 10000, 256)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val bytes = factory.generateSecret(spec).encoded
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    fun verifyPin(context: Context, pinToVerify: String): Boolean {
        val prefs = getPrefs(context)
        val storedPin = prefs.getString(KEY_PIN, null) ?: return false
        val storedSalt = prefs.getString(KEY_PIN_SALT, null)

        if (storedSalt == null) {
            // Backward compatibility: old plain text PIN
            if (storedPin == pinToVerify) {
                // Migrate to hashed PIN
                setPin(context, pinToVerify)
                return true
            }
            return false
        }

        val hashedInput = hashPin(pinToVerify, storedSalt)
        return hashedInput == storedPin
    }

    fun setPin(context: Context, pin: String?) {
        if (pin == null) {
            getPrefs(context).edit {
                remove(KEY_PIN)
                remove(KEY_PIN_SALT)
            }
            return
        }

        val random = SecureRandom()
        val saltBytes = ByteArray(16)
        random.nextBytes(saltBytes)
        val salt = Base64.encodeToString(saltBytes, Base64.NO_WRAP)

        val hashedPin = hashPin(pin, salt)

        getPrefs(context).edit {
            putString(KEY_PIN, hashedPin)
            putString(KEY_PIN_SALT, salt)
        }
    }

    fun isBiometricEnabled(context: Context): Boolean {
        return getPrefs(context).getBoolean(KEY_BIOMETRIC_ENABLED, false)
    }

    fun setBiometricEnabled(context: Context, enabled: Boolean) {
        getPrefs(context).edit {
            putBoolean(KEY_BIOMETRIC_ENABLED, enabled)
        }
    }

    fun isHideAmountsEnabled(context: Context): Boolean {
        return getPrefs(context).getBoolean(KEY_HIDE_AMOUNTS, false)
    }

    fun setHideAmountsEnabled(context: Context, enabled: Boolean) {
        getPrefs(context).edit {
            putBoolean(KEY_HIDE_AMOUNTS, enabled)
        }
    }

    fun getCurrencyCode(context: Context): String {
        return getPrefs(context).getString(KEY_CURRENCY_CODE, DEFAULT_CURRENCY)
            ?: DEFAULT_CURRENCY
    }

    fun setCurrencyCode(context: Context, currencyCode: String) {
        getPrefs(context).edit {
            putString(KEY_CURRENCY_CODE, currencyCode)
        }
    }

    fun getCurrencySymbol(context: Context): String {
        val currencyCode = getCurrencyCode(context)
/*        return try {
            java.util.Currency.getInstance(currencyCode).symbol
        } catch (e: Exception) {
            "$"
        }*/
        return currencyCode
    }

    @SuppressLint("DefaultLocale")
    fun formatAmount(context: Context, amount: Double): String {
        val symbol = getCurrencySymbol(context)
        return "$symbol${String.format("%.2f", amount)}"
    }

    fun getLanguageCode(context: Context): String {
        return getPrefs(context).getString(KEY_LANGUAGE_CODE, DEFAULT_LANGUAGE)
            ?: DEFAULT_LANGUAGE
    }

    fun setLanguageCode(context: Context, langCode: String) {
        getPrefs(context).edit {
            putString(KEY_LANGUAGE_CODE, langCode)
        }
    }

    fun isAnalyticsEnabled(context: Context): Boolean {
        return getPrefs(context).getBoolean(KEY_ANALYTICS_ENABLED, true)
    }

    fun setAnalyticsEnabled(context: Context, enabled: Boolean) {
        getPrefs(context).edit {
            putBoolean(KEY_ANALYTICS_ENABLED, enabled)
        }
    }

    fun isOnboardingCompleted(context: Context): Boolean {
        return getPrefs(context).getBoolean(KEY_ONBOARDING_COMPLETED, false)
    }

    fun setOnboardingCompleted(context: Context, completed: Boolean) {
        getPrefs(context).edit {
            putBoolean(KEY_ONBOARDING_COMPLETED, completed)
        }
    }

}