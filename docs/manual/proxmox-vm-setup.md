# Proxmox-VM für den Familienplaner

Stand: 20.12.2026 · Status: **Entwurf**. Die Hosting-Entscheidung ist noch offen (siehe Hinweis unten).

Anleitung für die Einrichtung einer Debian-VM auf dem vorhandenen Proxmox-VE-Host zu Hause. Die VM
`family-plan-prod` betreibt den Spring-Boot-Server und PostgreSQL (siehe Entscheidungen
[0001](../entscheidungen/0001-technologie-stack.md) und [0002](../entscheidungen/0002-datenbank.md)). Aufbau und Werte
folgen der bewährten VM des Projekts scuba-crm, die auf demselben Host läuft.

**Host:** Intel i5-9500 (6 Kerne / 6 Threads), 16 GB RAM, NVMe-SSD (Proxmox + VMs) und 320-GB-HDD (Backups,
Storage `hdd-backup`). Auf dem Host läuft bereits die VM `scuba-crm` (VM 100, 4 Kerne, 8 GB RAM).

| Eigenschaft | Wert |
|---|---|
| VM-ID | `200` |
| Name in Proxmox | `family-plan` |
| Rechnername | `family-plan-prod` |
| Benutzer | `family` |
| IP-Adresse | `192.168.178.212` |

> ⚠️ **Offene Entscheidung Hosting:** Wie die App von unterwegs erreichbar wird (NFA-26: kein VPN, NFA-28) und woher
> das HTTPS-Zertifikat kommt (NFA-22), ist noch nicht entschieden. Bei scuba-crm läuft das über einen Cloudflare
> Tunnel. Für den Familienplaner muss das gegen NFA-20 (keine Familiendaten bei Cloud-Anbietern) abgewogen werden,
> denn bei einem Tunnel laufen die Daten durch Cloudflare. Vor der Inbetriebnahme mit dem Skill
> `entscheidung-dokumentieren` festhalten. Die Abschnitte 1 bis 6 hängen nicht davon ab.

> 🔒 Passwörter, Schlüssel und Tokens gehören nie in dieses Repo (NFA-24). Sie kommen in den Passwort-Manager.

---

## 1. Debian-ISO herunterladen

Verwendet wird **Debian 13 „Trixie“**, netinst-ISO für amd64. Liegt die ISO von der scuba-crm-VM noch unter
`local` → ISO Images, kann sie wiederverwendet werden (eine neuere Punkt-Version ist trotzdem besser).

In der Proxmox-Shell (**Rechenzentrum → Node → Shell**). `wget` ermittelt die aktuelle Punkt-Version selbst:

```bash
cd /var/lib/vz/template/iso/
wget -r -l1 -nd -A 'debian-13.*-amd64-netinst.iso' \
  https://cdimage.debian.org/debian-cd/current/amd64/iso-cd/
wget -q https://cdimage.debian.org/debian-cd/current/amd64/iso-cd/SHA256SUMS
sha256sum -c SHA256SUMS --ignore-missing && rm SHA256SUMS
ls -lh                                     # ISO muss ca. 700–800 MB groß sein
```

> ⚠️ Bei „Download from URL“ in der Weboberfläche den **echten Dateinamen** aus dem Verzeichnis verwenden
> (z. B. `debian-13.2.0-amd64-netinst.iso`). Eine falsche URL lädt eine nur wenige KB große Fehlerseite herunter.
> Die VM meldet dann beim Booten „Could not read from CDROM (code 0003/0004)“.

---

## 2. VM anlegen („Create VM“)

### General

| Feld | Wert |
|---|---|
| Node | unverändert |
| VM ID | `200` |
| Name | `family-plan` |
| Resource Pool | leer |
| Start at boot *(Advanced)* | ✅ an |
| Start/Shutdown order *(Advanced)* | `2` (scuba-crm startet zuerst) |

### OS

| Feld | Wert |
|---|---|
| Medium | Use CD/DVD disc image file (iso) |
| Storage | `local` |
| ISO image | `debian-13.x.y-amd64-netinst.iso` |
| Guest OS Type | Linux |
| Version | 7.x - 2.6 Kernel |

### System

| Feld | Wert |
|---|---|
| Graphic card | Default |
| Machine | `q35` |
| BIOS | `SeaBIOS` |
| SCSI Controller | `VirtIO SCSI single` |
| Qemu Agent | ✅ an |
| Add TPM | ❌ aus |

### Disks

| Feld | Wert |
|---|---|
| Bus/Device | `SCSI` `0` |
| Storage | `local-lvm` (NVMe) |
| Disk size (GiB) | `12` |
| Cache | Default (No cache) |
| Discard | ✅ an |
| IO thread | ✅ an |
| SSD emulation *(Advanced)* | ✅ an |
| Backup *(Advanced)* | ✅ an |
| Read-only / Skip replication *(Advanced)* | ❌ aus |

> Die Disk liegt auf der **NVMe**, weil PostgreSQL viele kleine zufällige Zugriffe macht. 12 GB reichen für System
> (ca. 2–3 GB), App und Datenbank zum Start. Weil die Fotos in der Datenbank liegen (Entscheidung 0002), wächst sie
> mit der Zeit: Belegung mit `df -h /` im Blick behalten. Die Disk lässt sich jederzeit vergrößern
> (**VM → Hardware → Hard Disk → Disk Action → Resize**, danach in der VM die Partition erweitern), aber kaum
> verkleinern.

### CPU

| Feld | Wert |
|---|---|
| Sockets | `1` |
| Cores | `2` |
| Type | `host` |
| VCPUs / CPU limit / CPU units / Affinity *(Advanced)* | Standard bzw. leer |
| Enable NUMA *(Advanced)* | ❌ aus |

> Kerne werden nicht fest reserviert. scuba-crm (4) und Familienplaner (2) zusammen nutzen alle 6 Kerne; bei der
> geringen Last einer Familien-App ist das unkritisch.

### Memory

| Feld | Wert |
|---|---|
| Memory (MiB) | `2048` |
| Minimum memory (MiB) *(Advanced)* | `2048` |
| Ballooning Device *(Advanced)* | ✅ an |
| KSM erlaubt *(Advanced)* | ✅ an |

> **Minimum = Memory**, damit Proxmox der VM nie RAM entzieht (Java und PostgreSQL vertragen schrumpfenden Speicher
> schlecht). Aufteilung des Hosts: 8 GB scuba-crm, 2 GB Familienplaner, 6 GB für Proxmox und Puffer.
>
> 2 GB sind knapp für Spring Boot und PostgreSQL zusammen. Die JVM nimmt sich ohne Vorgabe nur ein Viertel des RAMs
> als Heap (ca. 512 MB). Das reicht für den Start; wird es eng, in der systemd-Unit `-Xmx` setzen bzw. die VM auf
> 3–4 GB erhöhen (VM herunterfahren, **Hardware → Memory**). Den echten Verbrauch zeigt **VM → Summary**.

### Network

| Feld | Wert |
|---|---|
| Bridge | `vmbr0` |
| VLAN Tag | leer |
| Model | `VirtIO (paravirtualized)` |
| MAC address | `auto` |
| Firewall | ✅ an |

### Confirm

| Key | Erwarteter Wert |
|---|---|
| name | `family-plan` |
| onboot | `1` |
| ostype | `l26` |
| ide2 | `local:iso/debian-13…-netinst.iso,media=cdrom` |
| machine | `q35` |
| agent | `1` |
| scsihw | `virtio-scsi-single` |
| scsi0 | `local-lvm:12,discard=on,iothread=on,ssd=1` |
| sockets / cores | `1` / `2` |
| cpu | `host` |
| memory / balloon | `2048` / `2048` |
| net0 | `virtio,bridge=vmbr0,firewall=1` |

✅ **„Start after created“** anhaken → **Finish** → VM auswählen → **Console**.

---

## 3. Debian installieren

In der Console: **„Install“** (textbasiert) oder „Graphical install“.

| Schritt | Eingabe |
|---|---|
| Sprache / Standort / Tastatur | Deutsch / Deutschland / Deutsch |
| Netzwerk | automatisch per DHCP (feste IP siehe Abschnitt 5) |
| Rechnername | `family-plan-prod` |
| Domain | leer |
| Root-Passwort | **leer lassen** → root wird gesperrt, der erste Benutzer bekommt `sudo` |
| Benutzer | Name `family`, Benutzername `family`, starkes Passwort (Passwort-Manager) |
| Zeitzone | Berlin |
| Partitionierung | „Geführt – vollständige Festplatte verwenden“ → die 12-GB-Disk → „Alle Dateien auf eine Partition“ |
| Paketmanager-Spiegel | Deutschland → `deb.debian.org` |
| Popularity-Contest | Nein |
| Softwareauswahl | **nur** „SSH server“ und „Standard-Systemwerkzeuge“ (keine Desktop-Umgebung!) |
| GRUB | Ja, auf `/dev/sda` installieren |

Danach in Proxmox **VM → Hardware → CD/DVD Drive → „Do not use any media“**, damit nicht wieder der Installer bootet.

---

## 4. Nacharbeiten in der VM

```bash
sudo apt update && sudo apt full-upgrade -y
sudo apt install -y qemu-guest-agent curl rsync
sudo systemctl enable --now qemu-guest-agent
```

Danach zeigt Proxmox unter **VM → Summary** die IP-Adresse an. SSH-Key vom eigenen Rechner hinterlegen:

```bash
ssh-copy-id family@<ip-der-vm>
```

Von einem Windows-Rechner (dort gibt es kein `ssh-copy-id`) in PowerShell:

```powershell
type $env:USERPROFILE\.ssh\id_ed25519.pub | ssh family@192.168.178.212 "mkdir -p ~/.ssh && chmod 700 ~/.ssh && cat >> ~/.ssh/authorized_keys && chmod 600 ~/.ssh/authorized_keys"
```

Anmeldung per Passwort über SSH abschalten, **erst wenn alle Admins (beide Eltern) ihren Key hinterlegt haben** und
der Login per Key funktioniert:

```bash
echo 'PasswordAuthentication no' | sudo tee /etc/ssh/sshd_config.d/10-no-password.conf
sudo systemctl reload ssh
```

**Automatische Sicherheitsupdates** (Pflicht nach NFA-28, sobald die App von außen erreichbar ist):

```bash
sudo apt install -y unattended-upgrades
sudo dpkg-reconfigure -plow unattended-upgrades
```

---

## 5. Feste IP-Adresse

Die VM läuft unter **`192.168.178.212`** (außerhalb des DHCP-Bereichs der Fritzbox), fest im OS eingestellt. Debian
verwendet `/etc/network/interfaces` (kein netplan).

Über die **Proxmox-Konsole** (nicht per SSH, die Verbindung bricht beim Umstellen ab):

```bash
ip -br a                                   # Schnittstelle ermitteln: ens18
sudo nano /etc/network/interfaces
```

Den DHCP-Block (`allow-hotplug ens18` / `iface ens18 inet dhcp`) ersetzen durch:

```
auto ens18
iface ens18 inet static
    address 192.168.178.212/24
    gateway 192.168.178.1
```

```bash
sudo reboot
# danach DNS eintragen (vorher hat dhcpcd die Datei verwaltet):
printf 'nameserver 192.168.178.1\n' | sudo tee /etc/resolv.conf
ip -br a && ping -c 3 deb.debian.org
```

IPv6 bezieht die VM weiterhin automatisch per SLAAC von der Fritzbox.

---

## 6. Backups

Der Storage `hdd-backup` auf der HDD und die Mail-Benachrichtigungen sind auf dem Host schon eingerichtet (siehe
Anleitung der scuba-crm-VM). Es muss nur die neue VM in die Sicherung aufgenommen werden.

**Rechenzentrum → Backup → bestehenden Job bearbeiten** → unter Selection zusätzlich VM `200` (`family-plan`)
anhaken. Alternativ ein eigener Job mit denselben Werten:

| Feld | Wert |
|---|---|
| Storage | `hdd-backup` |
| Schedule | täglich `03:30` (nach dem scuba-crm-Backup) |
| Selection | VM `200` `family-plan` |
| Mode | `Snapshot` |
| Compression | `ZSTD` |
| Vorhaltung | Behalte letzte `7`, wöchentlich `4`, monatlich `3` |
| Benachrichtigung | „Benachrichtigungssystem verwenden“ |

Ersten Lauf sofort starten: Job auswählen → **„Jetzt ausführen“** → im Aufgaben-Log `TASK OK`.

> Automatische Sicherungen sind nach NFA-30 erst nach Version 1 Pflicht. Der VM-Snapshot kostet aber nichts und
> schützt schon während der Entwicklung.

### Wiederherstellen

In der deutschen Oberfläche heißt die Funktion **„Zurückspielen“**: **`hdd-backup` → Backups → Eintrag →
Zurückspielen**, dort ist die Ziel-VM-ID wählbar.

**Ernstfall:** defekte VM 200 stoppen, Backup auf **VM 200** zurückspielen, starten.

**Test-Wiederherstellung** (für NFA-30 mindestens einmal durchführen und hier mit Datum vermerken):

1. Zurückspielen mit Storage `local-lvm`, **VM `999`**, ✅ Eindeutig, ❌ nach dem Zurückspielen starten
2. **Vor dem Start** entschärfen (die Kopie hat dieselbe IP):
   - Hardware → Netzwerkgerät → ✅ **Trennen** (`link_down=1`)
   - Optionen → **Beim Booten starten** → aus
3. Starten, in der Konsole als `family` prüfen:
   ```bash
   systemctl is-active postgresql family-plan
   curl -s http://127.0.0.1:8080/actuator/health
   ```
4. VM 999 stoppen → **Mehr → Entfernen** (✅ aus Jobkonfigurationen entfernen, ✅ nicht referenzierte Datenträger
   zerstören). Vorher prüfen, dass wirklich **999** dasteht.

> ⚠️ Ein Backup im selben Rechner schützt nicht vor Hardware-Totalausfall, Diebstahl oder Brand. Dafür ist die
> verschlüsselte Sicherung an einem zweiten Ort vorgesehen (NFA-33, nach Version 1).

---

## 7. Laufzeitumgebung einrichten

Debian 13 liefert OpenJDK 21 und PostgreSQL 17, passend zu Entscheidung 0001 (Java 21) und 0002 (PostgreSQL):

```bash
sudo apt install -y openjdk-21-jre-headless postgresql
mkdir -p /home/family/family-plan/{app,config}
chmod 700 /home/family/family-plan/config
```

Datenbank und Benutzer anlegen. Das Passwort neu erzeugen und im Passwort-Manager ablegen, nicht ins Repo:

```bash
sudo -u postgres psql <<'SQL'
CREATE USER family_plan WITH PASSWORD '<neues-passwort>';
CREATE DATABASE family_plan OWNER family_plan;
SQL
```

In PostgreSQL heißen Datenbank und Benutzer `family_plan`, weil ein Bindestrich in Namen sonst überall in
Anführungszeichen stehen müsste.

PostgreSQL lauscht in der Standardeinstellung nur auf `localhost`. Das bleibt so, die App läuft in derselben VM.

✅ Auf `family-plan-prod` erledigt (20.12.2026): JDK, PostgreSQL, die Verzeichnisse unter `/home/family/family-plan` sowie
Datenbank und Benutzer `family_plan` sind eingerichtet.

**Noch offen** (folgt mit der ersten Inbetriebnahme bzw. der Hosting-Entscheidung):

- systemd-Unit `family-plan.service` für das Spring-Boot-JAR (das Angular-Frontend ist darin enthalten, es läuft
  nur **ein** Programm, siehe Entscheidung 0001)
- Konfiguration unter `/home/family/family-plan/config/application.properties` (Rechte `600`)
- Deploy-Skript vom Entwicklungsrechner
- Erreichbarkeit von unterwegs und HTTPS-Zertifikat (NFA-22, NFA-26, NFA-28)
- Notfall-Zugang am Server (offener Punkt aus Spezifikation [001](../spezifikationen/001-grundgeruest.md))
