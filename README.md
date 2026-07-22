# StormWeapons - RPG Weapon Engine
*Created by davvrbbani*

---

### ⚠️ Hak Cipta & Perlindungan Karya Digital
**Seluruh kode sumber dan aset di dalam repositori ini dilindungi di bawah hak cipta digital milik davvrbbani.**
* **DILARANG** menyalin, memodifikasi sebagian/seluruhnya, menyebarluaskan kembali, atau memperjualbelikan produk ini tanpa izin tertulis dari pemilik hak cipta.
* Pelanggaran terhadap ketentuan ini akan diproses hukum sesuai dengan ketentuan perlindungan hak cipta digital yang berlaku.

---

StormWeapons adalah framework dan engine senjata RPG berkinerja tinggi yang dibuat khusus untuk server Minecraft Paper/Purpur. Plugin ini memungkinkan Anda membuat senjata kustom dengan kemampuan unik sepenuhnya melalui file konfigurasi YAML, tanpa memerlukan MMOItems atau MythicCrucible.

---

## 🛠️ Daftar Perintah (Commands)

Semua perintah utama di bawah ini memerlukan permission `stormweapons.admin`. Anda bisa menggunakan `/stormweapons` atau alias singkatnya yaitu `/sw`.

| Perintah | Deskripsi | Parameter |
| :--- | :--- | :--- |
| `/sw reload` | Mengosongkan cache cooldown dan memuat ulang seluruh file konfigurasi senjata dari folder `weapons/`. | *(Tidak ada)* |
| `/sw list` | Menampilkan seluruh ID senjata kustom yang berhasil dimuat oleh sistem. | *(Tidak ada)* |
| `/sw give <player> <weapon_id>` | Memberikan item senjata kustom tertentu ke inventory target pemain. | `player`: Nama pemain aktif<br>`weapon_id`: ID Senjata (sesuai nama file YAML) |
| `/sw gui` | Membuka GUI kategori pemilihan senjata (Common, Rare, Epic, Legendary, Mythic, God) untuk pemain OP/Admin. | *(Tidak ada)* |

---

## 🔑 Permissions

* **`stormweapons.admin`**
  * **Deskripsi:** Memberikan akses ke semua perintah admin (`/sw reload`, `/sw give`, `/sw list`, `/sw gui`).
  * **Default:** Operator (OP)

---

## ⚙️ Opsi Konfigurasi YML Baru

Sekarang Anda dapat menyesuaikan konfigurasi berikut di file senjata kustom Anda:

1. **`rarity`**: Kelompok kelangkaan senjata untuk kategori di GUI (`COMMON`, `RARE`, `EPIC`, `LEGENDARY`, `MYTHIC`, `GOD`). Jika kosong, sistem akan mendeteksinya otomatis dari lore.
2. **`projectile-speed-multiplier`**: Mengalikan kecepatan anak panah yang ditembakkan (contoh `5.0` untuk super cepat bak kilat).
3. **`projectile-split-amount`**: Menggandakan anak panah yang ditembakkan menjadi beberapa bagian (contoh `1000` anak panah).
4. **`enchantments`**: Menambahkan enchantment dengan level kustom (contoh perlindungan level 10).
5. **Armor Attributes**: Atribut tambahan seperti darah maksimal (`max_health`), armor, dll., otomatis diterapkan ke slot yang tepat sesuai jenis baju besi saat dipakai (misal kepala untuk helmet, dada untuk chestplate).

---

## ⚡ Trigger Types Yang Didukung

Anda dapat memicu ability pada senjata berdasarkan berbagai aksi pemain. Berikut adalah trigger kustom yang didukung di file YAML:

1. `LEFT_CLICK`: Saat pemain melakukan klik kiri ke udara atau memukul block.
2. `RIGHT_CLICK`: Saat pemain melakukan klik kanan ke udara atau block.
3. `BOW_SHOOT`: Saat menembakkan busur kustom.
4. `PROJECTILE_HIT`: Saat anak panah/proyektil yang ditembakkan dari busur kustom mengenai block atau entity.
5. `ENTITY_HIT`: Saat pemain memukul entity lain secara langsung dengan senjata.
6. `SWAP`: Saat pemain menukar posisi item di tangan utama dengan tangan kiri (tombol F).
7. `DROP`: Saat pemain mencoba membuang senjata (tombol Q). *Aksi drop item akan otomatis digagalkan agar senjata tidak hilang.*
8. `SNEAK`: Saat pemain mulai berjongkok (tombol Shift).
9. `SPRINT`: Saat pemain mulai berlari cepat.
10. `KILL`: Saat pemain berhasil membunuh mob atau pemain lain menggunakan senjata kustom.

---

## 🌟 Daftar Ability Bawaan

Semua ability dikonfigurasi secara generik di YAML senjata. Anda bisa mengatur particle, sound, damage, radius, dan parameter kustom lainnya langsung di file konfigurasi.

* **`LIGHTNING`**: Menyambar target block atau entity dengan petir visual dan memberikan damage area.
* **`FIRE`**: Membakar target entity tunggal atau memicu ledakan api area dengan partikel `FLAME`.
* **`FREEZE`**: Memberikan efek visual kedinginan (powder snow ticks) serta efek Slowness III ke target.
* **`DASH`**: Meluncurkan pemain ke depan searah pandangan mata pemain dengan dorongan kustom.

---

## 📝 Contoh Konfigurasi Senjata Dewa (`weapons/god_bow.yml`)

```yaml
weapon-version: 1
id: "god_bow"
rarity: "GOD"
material: "BOW"
custom-model-data: 11004
display-name: "<gradient:#FF007F:#7F00FF><bold>👑 THE ORIGINAL GOD BOW 👑</bold></gradient>"
lore:
  - "<gray>Rarity: <gradient:#FF007F:#7F00FF><bold>GOD</bold></gradient></gray>"
  - ""
  - "<yellow>Tembak Panah:</yellow> <white>Membelah panah menjadi 1000!</white>"
  - ""
  - "<gold>Efek Pasif Utama:</gold>"
  - "<gray>» Darah Maksimum (+40 HP / 20 Hati)</gray>"
  - "<gray>» Kecepatan Berlari (Speed IV)</gray>"
  - "<gray>» Pemulihan Cepat (Regeneration V)</gray>"

projectile-split-amount: 1000

attributes:
  generic.max_health: 40.0
  generic.movement_speed: 0.08
  attack_damage: 25.0

passives:
  - type: "SPEED"
    amplifier: 3
  - type: "REGENERATION"
    amplifier: 4

enchantments:
  unbreaking: 10
  power: 10
  infinity: 1
```


<!-- github badge hunt trigger -->
