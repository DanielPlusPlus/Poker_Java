!include "LogicLib.nsh"
!include "nsDialogs.nsh"
!include "WinMessages.nsh"

Name "POKER"

OutFile "PokerInstaller.exe"
InstallDir "$PROGRAMFILES\POKER"
InstallDirRegKey HKLM "Software\POKER" "InstallDir"
Icon "assets\images\icons\icon.ico"
UninstallIcon "assets\images\icons\icon.ico"
RequestExecutionLevel admin

Var DatabaseDialog
Var DatabaseUrl
Var DatabaseUsername
Var DatabasePassword
Var DatabaseUrlInput
Var DatabaseUsernameInput
Var DatabasePasswordInput
Var KeepExistingConfig

Page directory
Page custom DatabasePageCreate DatabasePageLeave
Page instfiles

UninstPage uninstConfirm
UninstPage instfiles

Function .onInit
    SetShellVarContext all
FunctionEnd

Function un.onInit
    SetShellVarContext all
FunctionEnd

Function DatabasePageCreate
    nsDialogs::Create 1018
    Pop $DatabaseDialog
    ${If} $DatabaseDialog == error
        Abort
    ${EndIf}

    ${NSD_CreateLabel} 0 0 100% 20u "Enter Oracle connection settings. The Oracle service must already exist and be running."
    Pop $0

    ${NSD_CreateLabel} 0 22u 100% 12u "JDBC URL"
    Pop $0
    ${NSD_CreateText} 0 34u 100% 14u "jdbc:oracle:thin:@//localhost:1521/xepdb1"
    Pop $DatabaseUrlInput

    ${NSD_CreateLabel} 0 55u 100% 12u "Database username"
    Pop $0
    ${NSD_CreateText} 0 67u 100% 14u ""
    Pop $DatabaseUsernameInput

    ${NSD_CreateLabel} 0 88u 100% 12u "Database password"
    Pop $0
    ${NSD_CreateText} 0 100u 100% 14u ""
    Pop $DatabasePasswordInput
    SendMessage $DatabasePasswordInput ${EM_SETPASSWORDCHAR} 42 0

    nsDialogs::Show
FunctionEnd

Function DatabasePageLeave
    ${NSD_GetText} $DatabaseUrlInput $DatabaseUrl
    ${NSD_GetText} $DatabaseUsernameInput $DatabaseUsername
    ${NSD_GetText} $DatabasePasswordInput $DatabasePassword
    StrCpy $KeepExistingConfig "0"

    ${If} $DatabaseUrl == ""
    ${OrIf} $DatabaseUsername == ""
    ${OrIf} $DatabasePassword == ""
        MessageBox MB_ICONEXCLAMATION "Fill in the JDBC URL, database username, and password."
        Abort
    ${EndIf}

    IfFileExists "$INSTDIR\app\.env" 0 config_page_done
    MessageBox MB_ICONQUESTION|MB_YESNO "A database configuration already exists. Replace it?" IDNO keep_config
    Goto config_page_done

keep_config:
    StrCpy $KeepExistingConfig "1"

config_page_done:
FunctionEnd

Section "Install"
    SetOutPath "$INSTDIR"
    File /r "target\jpackage\POKER\*"

    StrCmp $KeepExistingConfig "1" config_complete
    CreateDirectory "$INSTDIR\app"
    ClearErrors
    FileOpen $0 "$INSTDIR\app\.env" w
    IfErrors config_write_failed
    FileWrite $0 "POKER_DB_URL=$DatabaseUrl$\r$\n"
    FileWrite $0 "POKER_DB_USERNAME=$DatabaseUsername$\r$\n"
    FileWrite $0 "POKER_DB_PASSWORD=$DatabasePassword$\r$\n"
    FileClose $0
    Goto config_complete

config_write_failed:
    MessageBox MB_ICONSTOP "Could not write the database configuration to $INSTDIR\app\.env."
    Abort

config_complete:
    StrCpy $DatabasePassword ""

    WriteRegStr HKLM "Software\POKER" "InstallDir" "$INSTDIR"
    WriteUninstaller "$INSTDIR\Uninstall.exe"

    CreateDirectory "$SMPROGRAMS\POKER"
    CreateShortCut "$SMPROGRAMS\POKER\POKER.lnk" "$INSTDIR\POKER.exe" "" "$INSTDIR\app\assets\images\icons\icon.ico" 0 SW_SHOWNORMAL "" "$INSTDIR\app"
    CreateShortCut "$SMPROGRAMS\POKER\PokerSecondPlayer.lnk" "$INSTDIR\PokerSecondPlayer.exe" "" "$INSTDIR\app\assets\images\icons\icon.ico" 0 SW_SHOWNORMAL "" "$INSTDIR\app"
    CreateShortCut "$SMPROGRAMS\POKER\Uninstall POKER.lnk" "$INSTDIR\Uninstall.exe"
    CreateShortCut "$DESKTOP\POKER.lnk" "$INSTDIR\POKER.exe" "" "$INSTDIR\app\assets\images\icons\icon.ico" 0 SW_SHOWNORMAL "" "$INSTDIR\app"

    WriteRegStr HKLM "Software\Microsoft\Windows\CurrentVersion\Uninstall\POKER" "DisplayName" "POKER"
    WriteRegStr HKLM "Software\Microsoft\Windows\CurrentVersion\Uninstall\POKER" "UninstallString" "$INSTDIR\Uninstall.exe"
    WriteRegStr HKLM "Software\Microsoft\Windows\CurrentVersion\Uninstall\POKER" "DisplayIcon" "$INSTDIR\app\assets\images\icons\icon.ico"
SectionEnd

Section "Uninstall"
    Delete "$SMPROGRAMS\POKER\POKER.lnk"
    Delete "$SMPROGRAMS\POKER\PokerSecondPlayer.lnk"
    Delete "$SMPROGRAMS\POKER\Uninstall POKER.lnk"
    RMDir "$SMPROGRAMS\POKER"
    Delete "$DESKTOP\POKER.lnk"
    RMDir /r "$INSTDIR"
    DeleteRegKey HKLM "Software\POKER"
    DeleteRegKey HKLM "Software\Microsoft\Windows\CurrentVersion\Uninstall\POKER"
SectionEnd
