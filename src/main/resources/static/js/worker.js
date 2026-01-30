const API_BASE = "http://localhost:8080/api";
let gridApi;
let workerId;
let currentTaskId = null;

$(document).ready(function() {
    // Check authentication
    if (!sessionStorage.getItem('userId') || sessionStorage.getItem('role') !== 'WORKER') {
        window.location.href = '/';
        return;
    }
    
    workerId = sessionStorage.getItem('userId');
    $('#workerName').text(sessionStorage.getItem('fullName'));
    
    initializeGrid();
    loadMyTasks();
    loadDashboard();
});

function initializeGrid() {
    const gridOptions = {
        columnDefs: [
            { field: "id", headerName: "ID", width: 70 },
            { field: "title", headerName: "Task Title", flex: 2 },
            { 
                field: "assignedByName", 
                headerName: "Assigned By", 
                width: 150 
            },
            { 
                field: "priority", 
                headerName: "Priority", 
                width: 120,
                cellRenderer: params => `<span class="priority-${params.value}">${params.value}</span>`
            },
            { 
                field: "status", 
                headerName: "Status", 
                width: 140,
                cellRenderer: params => `<span class="status-${params.value}">${params.value.replace('_', ' ')}</span>`
            },
            { field: "dueDate", headerName: "Due Date", width: 120 },
            { 
                headerName: "Actions", 
                width: 120,
                cellRenderer: params => `
                    <button class="action-btn edit" onclick="viewTask(${params.data.id})">
                        <i class="fas fa-eye"></i> View
                    </button>
                `,
                sortable: false,
                filter: false
            }
        ],
        defaultColDef: {
            sortable: true,
            resizable: true,
            filter: true
        },
        rowHeight: 50,
        pagination: true,
        paginationPageSize: 15
    };

    const gridDiv = document.querySelector('#taskGrid');
    gridApi = agGrid.createGrid(gridDiv, gridOptions);
}

function loadMyTasks() {
    $.ajax({
        url: `${API_BASE}/tasks/worker/${workerId}`,
        method: 'GET',
        success: function(data) {
            gridApi.setGridOption('rowData', data);
        },
        error: function(xhr) {
            console.error('Error loading tasks:', xhr);
        }
    });
}

function filterByStatus(status) {
    $.ajax({
        url: `${API_BASE}/tasks/filter`,
        method: 'GET',
        data: {
            userId: workerId,
            role: 'WORKER',
            status: status
        },
        success: function(data) {
            gridApi.setGridOption('rowData', data);
        },
        error: function(xhr) {
            console.error('Error filtering tasks:', xhr);
        }
    });
}

function loadDashboard() {
    $.ajax({
        url: `${API_BASE}/tasks/summary`,
        method: 'GET',
        data: {
            userId: workerId,
            role: 'WORKER'
        },
        success: function(data) {
            $('#totalTasks').text(data.totalTasks || 0);
            $('#pendingTasks').text(data.pendingTasks || 0);
            $('#inProgressTasks').text(data.inProgressTasks || 0);
            $('#completedTasks').text(data.completedTasks || 0);
        },
        error: function(xhr) {
            console.error('Error loading dashboard:', xhr);
        }
    });
}

function viewTask(id) {
    currentTaskId = id;
    
    $.ajax({
        url: `${API_BASE}/tasks/${id}`,
        method: 'GET',
        success: function(task) {
            $('#modalTitle').text(task.title);
            $('#modalDescription').text(task.description || 'No description provided');
            $('#modalPriority').html(`<span class="priority-${task.priority}">${task.priority}</span>`);
            $('#modalDueDate').text(task.dueDate || 'No due date');
            $('#modalStatus').html(`<span class="status-${task.status}">${task.status.replace('_', ' ')}</span>`);
            
            // Get assigned by name
            $.ajax({
                url: `${API_BASE}/users/${task.assignedBy}`,
                method: 'GET',
                success: function(user) {
                    $('#modalAssignedBy').text(user.fullName);
                }
            });
            
            $('#newStatus').val(task.status);
            $('#remarks').val(task.remarks || '');
            
            $('#taskModal').fadeIn();
        },
        error: function(xhr) {
            alert('Failed to load task details');
        }
    });
}

function updateStatus() {
    const status = $('#newStatus').val();
    const remarks = $('#remarks').val();
    
    $.ajax({
        url: `${API_BASE}/tasks/${currentTaskId}/status`,
        method: 'PUT',
        contentType: 'application/json',
        data: JSON.stringify({ status, remarks }),
        success: function() {
            alert('Task status updated successfully!');
            closeModal();
            loadMyTasks();
            loadDashboard();
        },
        error: function(xhr) {
            alert('Failed to update task status');
        }
    });
}

function closeModal() {
    $('#taskModal').fadeOut();
    currentTaskId = null;
}

function logout() {
    sessionStorage.clear();
    window.location.href = '/';
}

// Close modal on outside click
window.onclick = function(event) {
    const modal = document.getElementById('taskModal');
    if (event.target == modal) {
        closeModal();
    }
}
