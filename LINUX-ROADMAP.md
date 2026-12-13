# Roadmap Ubuntu / PRoot

Dukungan distro tanpa root membutuhkan:
1. PRoot binary untuk ABI Android (arm64-v8a, armeabi-v7a, x86_64).
2. Root filesystem distro sesuai arsitektur.
3. Ekstraksi rootfs dan konfigurasi linker/library.
4. Pengelolaan proses, sinyal, dan emulasi mount.
5. Terminal PTY agar bash, nano, ssh, dan aplikasi interaktif berjalan benar.

Rilis produksi harus mengambil binary/rootfs dari sumber resmi/terverifikasi, memeriksa SHA-256, mematuhi lisensi distro, dan menyediakan penghapusan data distro.
