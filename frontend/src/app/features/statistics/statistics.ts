import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import type { EChartsOption } from 'echarts';
import { BarChart } from 'echarts/charts';
import { GridComponent, TitleComponent, TooltipComponent } from 'echarts/components';
import * as echarts from 'echarts/core';
import { CanvasRenderer } from 'echarts/renderers';
import { NgxEchartsDirective, provideEchartsCore } from 'ngx-echarts';
import { DaySelector } from '../edt/components/day-selector/day-selector';
import { WeekSelector } from '../edt/components/week-selector/week-selector';
import { MAX_DATE, MIN_DATE } from '../edt/edt.constants';
import { formatWeekStart, getWeekStart } from '../edt/utils/date-utils';
import { IndividualRoomUsageStats } from './models/individual-room-usage-stats';
import { RoomUsageStats } from './models/room-usage-stats';
import { RoomUsageStatsService } from './services/room-usage-stats';

echarts.use([TitleComponent, TooltipComponent, GridComponent, BarChart, CanvasRenderer]);

export type PeriodType = 'YEAR' | 'SEMESTER_1' | 'SEMESTER_2' | 'WEEK' | 'DAY';

export interface PeriodOption {
  label: string;
  value: PeriodType;
}

@Component({
  selector: 'app-statistics',
  standalone: true,
  imports: [CommonModule, FormsModule, NgxEchartsDirective, WeekSelector, DaySelector],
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
    { label: 'Jour spécifique', value: 'DAY' },
  ];
  selectedPeriodType: PeriodType = 'DAY';

  currentWeekStart = signal<Date>(getWeekStart(new Date()));
  currentDay = signal<Date>(new Date());
  stats: RoomUsageStats[] = [];
  individualStats: IndividualRoomUsageStats[] = [];
  chartOption: EChartsOption = {};
  individualChartOption: EChartsOption = {};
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

  onDayChange(newDate: Date): void {
    this.currentDay.set(newDate);
    if (this.selectedPeriodType === 'DAY') {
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
    } else if (this.selectedPeriodType === 'DAY') {
      const dayStr = formatWeekStart(this.currentDay());
      startStr = dayStr;
      endStr = dayStr;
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

        // Fetch individual stats after type stats
        this.roomStatsService.getIndividualRoomUsageStats(startStr, endStr).subscribe({
          next: (indStats) => {
            this.individualStats = indStats;
            this.updateIndividualChart();
            this.isLoading = false;
          },
          error: (err) => {
            console.error('Failed to load individual statistics', err);
            this.isLoading = false;
          },
        });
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
        textStyle: {
          fontFamily: 'Inter',
        },
      },
      grid: {
        left: 50,
        right: 100,
        bottom: 50,
      },
      tooltip: {
        trigger: 'axis',
        valueFormatter: (value: any) => Number(value).toFixed(2) + '%',
      },
      xAxis: {
        type: 'category',
        data: categories,
        name: 'Types de salle',
        axisLine: {
          show: true,
          lineStyle: {
            color: '#8d8d8d',
          },
        },
        axisTick: {
          show: false,
        },
      },
      yAxis: {
        type: 'value',
        name: 'Occupation (%)',
        max: 100,
        axisLine: {
          show: true,
          lineStyle: {
            color: '#8d8d8d',
          },
        },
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
            formatter: (params: any) => Number(params.value).toFixed(2) + '%',
          },
        },
      ],
    };
  }

  updateIndividualChart(): void {
    const sortedStats = [...this.individualStats].sort((a, b) => {
      if (a.roomType !== b.roomType) {
        return a.roomType.localeCompare(b.roomType);
      }
      return a.roomName.localeCompare(b.roomName);
    });

    const categories = sortedStats.map((s) => s.roomName);
    const data = sortedStats.map((s) => {
      let color = '#fff';
      if (s.roomType === 'STANDARD') {
        color = '#db61ac';
      } else if (s.roomType === 'COMPUTER') {
        color = '#23a06a';
      } else if (s.roomType === 'OTHER') {
        color = '#8f7ee8';
      }

      return {
        value: s.usagePercentage,
        itemStyle: {
          color: color,
        },
      };
    });

    this.individualChartOption = {
      title: {
        text: "Taux d'occupation par salle",
        left: 'center',
      },
      grid: {
        left: 50,
        right: 50,
        containLabel: true,
      },
      tooltip: {
        trigger: 'axis',
        valueFormatter: (value: any) => Number(value).toFixed(2) + '%',
      },
      xAxis: {
        type: 'category',
        data: categories,
        name: 'Salles',
        axisLine: {
          show: true,
          lineStyle: {
            color: '#8d8d8d',
          },
        },
        axisLabel: {
          rotate: 45,
        },
        axisTick: {
          show: false,
        },
      },
      yAxis: {
        type: 'value',
        name: 'Occupation (%)',
        max: 100,
        axisLine: {
          show: true,
          lineStyle: {
            color: '#8d8d8d',
          },
        },
      },
      series: [
        {
          data: data,
          type: 'bar',
          label: {
            show: false,
          },
        },
      ],
    };
  }
}
