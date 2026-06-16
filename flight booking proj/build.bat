@echo off
echo ==================================================
echo Compiling SkyStream Flight Booking System...
echo ==================================================

if not exist bin mkdir bin

:: Compile all files explicitly to prevent spaces in paths causing issues
javac -d bin -cp "lib/*" ^
 src\com\flightbooking\Main.java ^
 src\com\flightbooking\database\DatabaseHelper.java ^
 src\com\flightbooking\model\User.java ^
 src\com\flightbooking\model\Flight.java ^
 src\com\flightbooking\model\Seat.java ^
 src\com\flightbooking\model\Booking.java ^
 src\com\flightbooking\model\Payment.java ^
 src\com\flightbooking\dao\UserDAO.java ^
 src\com\flightbooking\dao\FlightDAO.java ^
 src\com\flightbooking\dao\SeatDAO.java ^
 src\com\flightbooking\dao\BookingDAO.java ^
 src\com\flightbooking\dao\PaymentDAO.java ^
 src\com\flightbooking\ui\MainFrame.java ^
 src\com\flightbooking\ui\LoginPanel.java ^
 src\com\flightbooking\ui\RegisterPanel.java ^
 src\com\flightbooking\ui\PassengerDashboard.java ^
 src\com\flightbooking\ui\FlightSearchPanel.java ^
 src\com\flightbooking\ui\SeatSelectionPanel.java ^
 src\com\flightbooking\ui\PaymentPanel.java ^
 src\com\flightbooking\ui\TicketPanel.java ^
 src\com\flightbooking\ui\BookingHistoryPanel.java ^
 src\com\flightbooking\ui\AdminDashboard.java ^
 src\com\flightbooking\ui\components\SeatButton.java ^
 src\com\flightbooking\ui\components\CustomCharts.java

if %errorlevel% neq 0 (
    echo.
    echo [ERROR] Compilation failed! Check the errors above.
    pause
    exit /b %errorlevel%
)

echo.
echo [SUCCESS] Compilation completed successfully. Classes saved in 'bin/'.
echo ==================================================
pause
