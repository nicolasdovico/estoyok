<?php

use Illuminate\Foundation\Inspiring;
use Illuminate\Support\Facades\Artisan;
use Illuminate\Support\Facades\Schedule;

Artisan::command('inspire', function () {
    $this->comment(Inspiring::quote());
})->purpose('Display an inspiring quote');

if (app()->environment('local')) {
    Schedule::command('whatsapp:keep-alive-guardian')->everyTwoMinutes();
    Schedule::command('checkins:verify-inactivity')->everyMinute()->withoutOverlapping(10);
    Schedule::command('checkins:send-reminders')->everyMinute();
    Schedule::command('users:send-activation-nudges')->everyMinute();
    Schedule::command('drive:cleanup-active')->everyMinute();
    Schedule::command('subscriptions:send-trial-reminders')->everyMinute();
    Schedule::command('subscriptions:check-expired-grace-periods')->everyMinute();
    Schedule::command('subscriptions:expire-trials')->everyMinute();
} else {
    Schedule::command('whatsapp:keep-alive-guardian')->everyTwoMinutes();
    Schedule::command('checkins:verify-inactivity')->everyMinute()->withoutOverlapping(10);
    Schedule::command('checkins:send-reminders')->everyFifteenMinutes();
    Schedule::command('users:send-activation-nudges')->hourly();
    Schedule::command('drive:cleanup-active')->everyTenMinutes();
    Schedule::command('subscriptions:send-trial-reminders')->daily();
    Schedule::command('subscriptions:check-expired-grace-periods')->daily();
    Schedule::command('subscriptions:expire-trials')->daily();
    Schedule::command('locations:prune-old')->dailyAt('04:00');
}
