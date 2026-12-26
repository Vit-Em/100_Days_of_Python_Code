[app]

# (str) Title of your application
title = Flash Cards Mobile

# (str) Package name
package.name = flashcards

# (str) Package domain (needed for android/ios packaging)
package.domain = com.vitem

# (str) Source code where the main.py live
source.dir = .

# (str) Application version
version = 0.6.0

# (str) Source code filename (let's keep it standard)
source.include_exts = py,png,jpg,kv,atlas,json,csv,txt

# (list) Source files to exclude (let empty to not exclude anything)
source.exclude_exts = spec, md, pyc, log, bat

# (list) List of directory to exclude (let empty to not exclude anything)
source.exclude_dirs = tests, bin, venv, .venv, .gemini, _logs, _archive.keep, .ruff_cache, .scannerwork, .buildozer, APK, tempt, __pycache__, screenshots, Materials, cloud
# (list) Application requirements
# CRITICAL: We need openssl and certifi for HTTPS requests to work on Android
# Optimized: Removed sub-dependencies managed by requests/p4a
# side_programs/icecream_logger.py is imported by Flash_Cards_v.0.6.0.py and modules/: icecream and its pure-Python dependencies
requirements = python3,kivy==2.3.0,kivymd==1.2.0,openssl,pillow,filetype,icecream==2.1.8,colorama,pygments,executing,asttokens

# (str) Supported orientation (landscape, portrait or all)
orientation = portrait

# (list) Permissions
# CRITICAL: Needed to fetch data from Google Cloud and save screenshots
android.permissions = INTERNET, ACCESS_NETWORK_STATE, WRITE_EXTERNAL_STORAGE, READ_EXTERNAL_STORAGE

# (int) Target Android API, should be as high as possible.
android.api = 33

# (int) Minimum API your APK will support.
android.minapi = 29

# (bool) Indicate if the application should be fullscreen or not
fullscreen = 0

# (str) Icon of the application
icon.filename = assets/FlashCards_app_icon.png

# (str) Presplash of the application
presplash.filename = assets/FlashCards_app_icon.png

# (list) Supported architectures
# You usually want to include x86 and x86_64 for emulator support
android.archs = arm64-v8a, x86_64

# (list) python-for-android extra args
android.p4a_extra_args = --env LDFLAGS="-z max-page-size=16384"
