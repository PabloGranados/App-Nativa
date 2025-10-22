# Script para instalar la APK y ver logs de debug

Write-Host "=== INSTALANDO APK ACTUALIZADA ===" -ForegroundColor Cyan
adb install -r app\build\outputs\apk\debug\app-debug.apk

if ($LASTEXITCODE -eq 0) {
    Write-Host "`n✅ APK instalada exitosamente" -ForegroundColor Green
    
    Write-Host "`n=== LIMPIANDO LOGCAT ===" -ForegroundColor Cyan
    adb logcat -c
    
    Write-Host "`n=== INICIANDO LA APP ===" -ForegroundColor Cyan
    adb shell am start -n com.escom.gestordearchivos/.MainActivity
    
    Start-Sleep -Seconds 2
    
    Write-Host "`n=== LOGS DE DEBUG (presiona Ctrl+C para detener) ===" -ForegroundColor Yellow
    Write-Host "Buscando información sobre directorios, permisos y carga de archivos...`n" -ForegroundColor Gray
    
    # Filtrar logs relevantes
    adb logcat FileRepository:D FileManagerViewModel:D AndroidRuntime:E *:S
} else {
    Write-Host "`n❌ Error al instalar la APK" -ForegroundColor Red
}
