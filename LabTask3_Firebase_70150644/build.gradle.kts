plugins {
    id("com.android.application") version "8.7.3" apply false
    id("com.google.gms.google-services") version "4.6.0" apply false

    dependencies {
        // Import the Firebase BoM
        implementation(platform("com.google.firebase:firebase-bom:35.2.0"))


        // TODO: Add the dependencies for Firebase products you want to use
        // When using the BoM, don't specify versions in Firebase dependencies
        // https://firebase.google.com/docs/android/setup#available-libraries
    }
}
