package com.hubu.cloud.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.hubu.cloud.common.PageResult;
import com.hubu.cloud.dto.SearchParamsDTO;
import com.hubu.cloud.entity.SearchResult;

/**
 * 搜索服务实现类
 * 提供湖大萧云云平台的搜索功能
 */
@Service
public class SearchService {

    // 模拟数据存储
    private static final Map<String, List<SearchResult>> searchData = new HashMap<>();
    private static final Map<String, Integer> searchCounts = new HashMap<>();
    private static final List<String> searchHistory = new ArrayList<>();

    static {
        initializeSearchData();
    }

    /**
     * 初始化搜索测试数据
     */
    private static void initializeSearchData() {
        // 功能模块数据
        List<SearchResult> functions = Arrays.asList(
                new SearchResult(1L, "课表查询", "查询个人课程表和考试安排", "function", "/schedule"),
                new SearchResult(2L, "教务系统", "学分查询、成绩查看、选课等", "function", "/academic"),
                new SearchResult(3L, "校园兼职", "校内勤工俭学岗位信息", "function", "/part-time"),
                new SearchResult(4L, "快递代拿", "校园快递代收服务", "function", "/express"),
                new SearchResult(5L, "跑腿服务", "校园跑腿代办服务", "function", "/errand"),
                new SearchResult(6L, "湖大夜市", "校园二手交易市场", "function", "/market"),
                new SearchResult(7L, "失物招领", "校园失物招领平台", "function", "/lost-found")
        );

        // 餐饮数据
        List<SearchResult> dining = Arrays.asList(
                new SearchResult(101L, "北区食堂", "北区学生食堂，提供各类美食", "dining", "/dining/north"),
                new SearchResult(102L, "南区食堂", "南区学生食堂，口味丰富", "dining", "/dining/south"),
                new SearchResult(103L, "教工餐厅", "教工专用餐厅，环境优雅", "dining", "/dining/staff"),
                new SearchResult(104L, "湖滨餐厅", "临湖餐厅，风景优美", "dining", "/dining/lakeside"),
                new SearchResult(105L, "清真食堂", "清真餐厅，民族风味", "dining", "/dining/halal")
        );

        // 导航数据
        List<SearchResult> navigation = Arrays.asList(
                new SearchResult(201L, "图书馆", "湖大萧云图书馆，学习圣地", "navigation", "/location/library"),
                new SearchResult(202L, "体育馆", "室内体育场馆，运动健身", "navigation", "/location/gym"),
                new SearchResult(203L, "行政楼", "学校行政办公楼", "navigation", "/location/admin"),
                new SearchResult(204L, "实验楼", "各学院实验室楼", "navigation", "/location/lab"),
                new SearchResult(205L, "宿舍区", "学生公寓住宿区域", "navigation", "/location/dorm")
        );

        // 论坛数据
        List<SearchResult> forum = Arrays.asList(
                new SearchResult(301L, "新生入学指南", "2024年新生入学必读攻略", "forum", "/forum/post/301"),
                new SearchResult(302L, "考研经验分享", "湖大学长考研心得体会", "forum", "/forum/post/302"),
                new SearchResult(303L, "校园生活攻略", "吃住行玩全方位指南", "forum", "/forum/post/303"),
                new SearchResult(304L, "社团招新", "各大社团招新信息汇总", "forum", "/forum/post/304"),
                new SearchResult(305L, "学术讲座预告", "本周精彩学术讲座推荐", "forum", "/forum/post/305")
        );

        // 活动数据
        List<SearchResult> activities = Arrays.asList(
                new SearchResult(401L, "春季运动会", "湖大萧云第45届春季田径运动会", "activity", "/activity/401"),
                new SearchResult(402L, "文艺晚会", "庆祝建校90周年文艺演出", "activity", "/activity/402"),
                new SearchResult(403L, "学术讲座", "著名学者专题学术报告会", "activity", "/activity/403"),
                new SearchResult(404L, "社团文化节", "百团大战社团文化展示", "activity", "/activity/404"),
                new SearchResult(405L, "志愿服务", "校园环保志愿活动招募", "activity", "/activity/405")
        );

        // 公告数据
        List<SearchResult> announcements = Arrays.asList(
                new SearchResult(501L, "选课通知", "2024-2025学年选课安排通知", "announcement", "/announcement/501"),
                new SearchResult(502L, "考试安排", "期末考试时间地点安排", "announcement", "/announcement/502"),
                new SearchResult(503L, "假期通知", "国庆节放假安排通知", "announcement", "/announcement/503"),
                new SearchResult(504L, "奖学金评选", "优秀学生奖学金评选办法", "announcement", "/announcement/504"),
                new SearchResult(505L, "疫情防控", "校园疫情防控最新要求", "announcement", "/announcement/505")
        );

        // 设置浏览量和点赞数
        Random random = new Random();
        for (List<SearchResult> results : Arrays.asList(functions, dining, navigation, forum, activities, announcements)) {
            for (SearchResult result : results) {
                result.setViewCount(random.nextInt(1000) + 100);
                result.setLikeCount(random.nextInt(100) + 10);
                result.setCreateTime(LocalDateTime.now().minusDays(random.nextInt(30)));
            }
        }

        searchData.put("function", functions);
        searchData.put("dining", dining);
        searchData.put("navigation", navigation);
        searchData.put("forum", forum);
        searchData.put("activity", activities);
        searchData.put("announcement", announcements);
    }

    /**
     * 综合搜索所有内容
     */
    public PageResult<SearchResult> searchAll(SearchParamsDTO params) {
        String keyword = params.getKeyword();
        if (keyword == null || keyword.trim().isEmpty()) {
            return new PageResult<>(new ArrayList<>(), 0L, params.getPage(), params.getSize());
        }

        // 搜索所有类别
        List<SearchResult> allResults = new ArrayList<>();
        for (List<SearchResult> results : searchData.values()) {
            allResults.addAll(filterResults(results, keyword));
        }

        // 分页处理
        return paginateResults(allResults, params);
    }

    /**
     * 搜索功能模块
     */
    public PageResult<SearchResult> searchFunctions(SearchParamsDTO params) {
        return searchByCategory("function", params);
    }

    /**
     * 搜索论坛帖子
     */
    public PageResult<SearchResult> searchPosts(SearchParamsDTO params) {
        return searchByCategory("forum", params);
    }

    /**
     * 搜索活动
     */
    public PageResult<SearchResult> searchActivities(SearchParamsDTO params) {
        return searchByCategory("activity", params);
    }

    /**
     * 搜索公告
     */
    public PageResult<SearchResult> searchAnnouncements(SearchParamsDTO params) {
        return searchByCategory("announcement", params);
    }

    /**
     * 按类别搜索
     */
    private PageResult<SearchResult> searchByCategory(String category, SearchParamsDTO params) {
        String keyword = params.getKeyword();
        List<SearchResult> results = searchData.getOrDefault(category, new ArrayList<>());
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            results = filterResults(results, keyword);
        }

        return paginateResults(results, params);
    }

    /**
     * 过滤搜索结果
     */
    private List<SearchResult> filterResults(List<SearchResult> results, String keyword) {
        return results.stream()
                .filter(result -> 
                    result.getTitle().toLowerCase().contains(keyword.toLowerCase()) ||
                    (result.getSummary() != null && result.getSummary().toLowerCase().contains(keyword.toLowerCase())) ||
                    (result.getContent() != null && result.getContent().toLowerCase().contains(keyword.toLowerCase()))
                )
                .collect(Collectors.toList());
    }

    /**
     * 分页处理
     */
    private PageResult<SearchResult> paginateResults(List<SearchResult> results, SearchParamsDTO params) {
        int total = results.size();
        int start = params.getOffset();
        int end = Math.min(start + params.getSize(), total);
        
        List<SearchResult> pageResults = start < total ? results.subList(start, end) : new ArrayList<>();
        
        return new PageResult<>(pageResults, (long) total, params.getPage(), params.getSize());
    }

    /**
     * 获取搜索建议
     */
    public List<String> getSearchSuggestions(String keyword) {
        if (keyword == null || keyword.length() < 2) {
            return new ArrayList<>();
        }

        List<String> suggestions = new ArrayList<>();
        String lowerKeyword = keyword.toLowerCase();

        // 从所有搜索数据中提取标题作为建议
        for (List<SearchResult> results : searchData.values()) {
            for (SearchResult result : results) {
                if (result.getTitle().toLowerCase().contains(lowerKeyword)) {
                    suggestions.add(result.getTitle());
                }
                if (suggestions.size() >= 10) break;
            }
            if (suggestions.size() >= 10) break;
        }

        return suggestions;
    }

    /**
     * 获取热门搜索
     */
    public List<String> getHotSearches() {
        // 基于实际搜索计数排序
        List<String> hotSearches = searchCounts.entrySet().stream()
                .sorted((a, b) -> Integer.compare(b.getValue(), a.getValue())) // 降序排列
                .map(Map.Entry::getKey)
                .limit(10) // 取前10个
                .collect(Collectors.toList());
        
        // 如果没有搜索数据，返回默认热门搜索
        if (hotSearches.isEmpty()) {
            hotSearches = Arrays.asList(
                    "课表查询", "教务系统", "校园兼职", "快递代拿", "湖大夜市",
                    "北区食堂", "图书馆", "考研", "奖学金", "社团招新"
            );
        }
        
        return hotSearches.subList(0, Math.min(8, hotSearches.size()));
    }

    /**
     * 保存搜索历史
     */
    public void saveSearchHistory(String keyword) {
        if (keyword != null && !keyword.trim().isEmpty()) {
            searchHistory.remove(keyword); // 移除已存在的
            searchHistory.add(0, keyword); // 添加到开头
            if (searchHistory.size() > 20) { // 限制历史记录数量
                searchHistory.remove(searchHistory.size() - 1);
            }
        }
    }

    /**
     * 获取搜索历史
     */
    public List<String> getSearchHistory() {
        return new ArrayList<>(searchHistory);
    }

    /**
     * 删除搜索历史
     */
    public void deleteSearchHistory(String keyword) {
        searchHistory.remove(keyword);
    }

    /**
     * 清空搜索历史
     */
    public void clearSearchHistory() {
        searchHistory.clear();
    }

    /**
     * 增加搜索计数
     */
    public void incrementSearchCount(String keyword) {
        searchCounts.put(keyword, searchCounts.getOrDefault(keyword, 0) + 1);
    }
}
