import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import type { EChartsOption } from 'echarts';
import { BarChart } from 'echarts/charts';
import { GridComponent, TitleComponent, TooltipComponent } from 'echarts/components';
import * as echarts from 'echarts/core';
import { CanvasRenderer } from 'echarts/renderers';
import { NgxEchartsDirective, provideEchartsCore } from 'ngx-echarts';
import { WeekSelector } from '../edt/components/week-selector/week-selector';
import { MAX_DATE, MIN_DATE } from '../edt/edt.constants';
import { formatWeekStart, getWeekStart } from '../edt/utils/date-utils';
import { RoomUsageStats } from './models/room-usage-stats';
import { RoomUsageStatsService } from './services/room-usage-stats';

echarts.use([TitleComponent, TooltipComponent, GridComponent, BarChart, CanvasRenderer]);

export type PeriodType = 'YEAR' | 'SEMESTER_1' | 'SEMESTER_2' | 'WEEK';

export interface PeriodOption {
  label: string;
  value: PeriodType;
}

@Component({
  selector: 'app-statistics',
  standalone: true,
  imports: [CommonModule, FormsModule, NgxEchartsDirective, WeekSelector],
  providers: [provideEchartsCore({ echarts })],
  templateUrl: './statistics.html',
  styleUrl: './statistics.css',
})
export class Statistics implements OnInit {
  private roomStatsService = inject(RoomUsageStatsService);

  readonly minDate = MIN_DATE;
  readonly maxDate = MAX_DATE;

  periodOptions: PeriodOption[] = [
    { label: 'Année 2025-2026', value: 'YEAR' },
    { label: 'Semestre 1', value: 'SEMESTER_1' },
    { label: 'Semestre 2', value: 'SEMESTER_2' },
    { label: 'Semaine spécifique', value: 'WEEK' },
  ];
  selectedPeriodType: PeriodType = 'WEEK';

  currentWeekStart = signal<Date>(getWeekStart(new Date()));
  stats: RoomUsageStats[] = [];
  chartOption: EChartsOption = {};
  isLoading = false;

  ngOnInit(): void {
    this.loadStats();
  }

  onPeriodTypeChange(): void {
    this.loadStats();
  }

  onWeekStartChange(newDate: Date): void {
    this.currentWeekStart.set(newDate);
    if (this.selectedPeriodType === 'WEEK') {
      this.loadStats();
    }
  }

  loadStats(): void {
    this.isLoading = true;

    let startStr: string;
    let endStr: string;

    if (this.selectedPeriodType === 'YEAR') {
      startStr = '2025-09-01';
      endStr = '2026-08-31';
    } else if (this.selectedPeriodType === 'SEMESTER_1') {
      startStr = '2025-09-01';
      endStr = '2026-01-31';
    } else if (this.selectedPeriodType === 'SEMESTER_2') {
      startStr = '2026-02-01';
      endStr = '2026-08-31';
    } else {
      const startDate = new Date(this.currentWeekStart());
      const endDate = new Date(startDate);
      endDate.setDate(endDate.getDate() + 6); // Sunday
      startStr = formatWeekStart(startDate);
      endStr = formatWeekStart(endDate);
    }

    this.roomStatsService.getRoomUsageStats(startStr, endStr).subscribe({
      next: (stats) => {
        this.stats = stats;
        this.updateChart();
        this.isLoading = false;
      },
      error: (err) => {
        console.error('Failed to load statistics', err);
        this.isLoading = false;
      },
    });
  }

  updateChart(): void {
    const typeTranslations: Record<string, string> = {
      STANDARD: 'Salles TD',
      COMPUTER: 'Salles info',
      OTHER: 'Autre',
    };

    const categories = this.stats.map((s) => typeTranslations[s.roomType] || s.roomType);
    const data = this.stats.map((s) => s.usagePercentage);

    this.chartOption = {
      title: {
        text: "Taux d'occupation par type de salle",
        left: 'center',
      },
      tooltip: {
        trigger: 'axis',
        formatter: '{b}: {c}%',
      },
      xAxis: {
        type: 'category',
        data: categories,
        axisLabel: {
          interval: 0,
          rotate: 30,
        },
      },
      yAxis: {
        type: 'value',
        name: 'Occupation (%)',
        max: 100,
      },
      series: [
        {
          data: data,
          type: 'bar',
          itemStyle: {
            color: '#3f51b5',
          },
          label: {
            show: true,
            position: 'top',
            formatter: '{c}%',
          },
        },
      ],
    };
  }
}
