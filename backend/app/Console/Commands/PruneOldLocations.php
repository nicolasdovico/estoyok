<?php

namespace App\Console\Commands;

use Illuminate\Console\Command;
use Illuminate\Support\Facades\DB;

class PruneOldLocations extends Command
{
    protected $signature = 'locations:prune-old {--days=30 : Días de retención} {--vacuum : Ejecutar VACUUM FULL al finalizar}';

    protected $description = 'Elimina puntos de location_histories antiguos en lotes para controlar el uso de disco';

    public function handle(): int
    {
        $days = (int) $this->option('days');
        $cutoff = now()->subDays($days);

        $totalDeleted = 0;
        do {
            $deleted = DB::table('location_histories')
                ->where('recorded_at', '<', $cutoff)
                ->limit(5000)
                ->delete();
            $totalDeleted += $deleted;
        } while ($deleted > 0);

        $failedDeleted = DB::table('failed_jobs')
            ->where('failed_at', '<', now()->subDays(15))
            ->delete();

        $this->info("Eliminados {$totalDeleted} registros de location_histories (> {$days} días) y {$failedDeleted} failed_jobs (> 15 días).");

        if ($this->option('vacuum')) {
            $this->info('Ejecutando VACUUM FULL location_histories...');
            DB::statement('VACUUM FULL location_histories');
            $this->info('VACUUM FULL completado.');
        }

        return Command::SUCCESS;
    }
}
