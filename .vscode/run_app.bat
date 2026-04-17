@echo off
set JAVAFX_OPTS=--module-path lib --add-modules javafx.controls,javafx.fxml
set PRISM_OPTS=-Dprism.order=sw -Dprism.verbose=true -Dprism.forceGPU=false
java %PRISM_OPTS% %JAVAFX_OPTS% -cp src/main/java com.jobapp.Main
pause