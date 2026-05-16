$ErrorActionPreference = 'Stop'

$dashboardSource = 'F:\workshop\demo36\frontend-dashboard.vue'
$dashboardTarget = 'F:\workshop\project-vue\src\components\SanitationDashboard.vue'
$layoutTarget = 'F:\workshop\project-vue\src\components\Layout.vue'

Copy-Item -LiteralPath $dashboardSource -Destination $dashboardTarget -Force

$content = Get-Content -Encoding UTF8 -Raw -LiteralPath $layoutTarget
$oldMenuPattern = '<el-menu-item disabled>排班考勤</el-menu-item>\s*<el-menu-item disabled>作业工单</el-menu-item>\s*<el-menu-item disabled>车辆设备</el-menu-item>'
$newMenu = @'
            <el-menu-item disabled>公厕保洁</el-menu-item>
            <el-menu-item disabled>清洁时段</el-menu-item>
            <el-menu-item disabled>今日考勤</el-menu-item>
            <el-menu-item disabled>请假假期</el-menu-item>
            <el-menu-item disabled>作业工单</el-menu-item>
            <el-menu-item disabled>车辆设备</el-menu-item>
            <el-menu-item disabled>绩效报表</el-menu-item>
'@

if ($content -notlike '*公厕保洁*') {
  $content = [regex]::Replace($content, $oldMenuPattern, $newMenu.TrimEnd())
  Set-Content -Encoding UTF8 -LiteralPath $layoutTarget -Value $content
}

Push-Location 'F:\workshop\project-vue'
npm.cmd run build
Pop-Location
